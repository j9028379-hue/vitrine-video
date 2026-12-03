package com.vitrinevideo.engine.interpreter

import org.json.JSONObject

/** Validates the official T1_BEAUTE contract and its historical Web T2 plan binding. */
object BeautyT1ContractParser {
    const val SOURCE_ID = "T1_BEAUTE"
    const val PACKAGE_ID = BeautyT1PlanParser.PACKAGE_ID
    private val fieldIds = listOf("salon", "service", "ville", "contact", "prix")
    private val expectedRenderTargets = linkedMapOf(
        "salon" to listOf("ouverture.nom", "fin.nom"),
        "service" to listOf("ouverture.prestation", "offre.prestation", "geste.prestation", "detail.prestation", "resultat.prestation", "fin.prestation"),
        "ville" to listOf("ouverture.ville", "offre.ville", "fin.ville"),
        "contact" to listOf("contact.numero", "fin.numero"),
        "prix" to listOf("offre.prix", "fin.prix")
    )
    private val states = listOf("A_GUIDE", "B_RECORDING", "C_REVIEW")
    private val specialitySessionIds = setOf(
        "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"
    )
    private val specialities = setOf("Coiffeur", "Coiffeuse", "Esthéticienne")
    private val binding = linkedMapOf(
        "salon" to "salon", "service" to "service", "ville" to "ville", "contact" to "contact",
        "prix" to "prix", "geste" to "geste", "detail" to "detail", "resultat" to "resultat", "cta" to "cta"
    )

    data class ValidatedContract(
        val templateId: String,
        val packageId: String,
        val version: String,
        val language: String,
        val fieldIds: List<String>,
        val requiredFieldIds: Set<String>,
        val scenes: List<String>,
        val screenIds: List<String>,
        val bindingFields: Map<String, String>,
        val plan: RenderPlan,
        val sourceContractJson: String
    )

    fun canParse(json: JSONObject): Boolean = json.optString("schema") == "vv.beaute.t1.runtime/1"

    fun validate(contract: JSONObject, plan: JSONObject): ValidatedContract {
        require(canParse(contract) && contract.getString("template_id") == SOURCE_ID) {
            "Contrat source Beauté T1 inconnu"
        }
        require(contract.getString("version") == "1.0.1")
        require(contract.getString("technical_renderer_id") == "T2") {
            "Renderer Web T2 historique absent du contrat Beauté"
        }
        val merchant = contract.getJSONObject("merchant_input")
        val fields = merchant.getJSONArray("fields")
        require(fields.length() == fieldIds.size)
        val required = linkedSetOf<String>()
        val renderTargets = linkedMapOf<String, List<String>>()
        fieldIds.forEachIndexed { i, id ->
            val f = fields.getJSONObject(i)
            require(f.getString("id") == id)
            require(f.getString("question").length > 5)
            require(f.getBoolean("required") == (i < 2))
            require(f.getInt("max_length") > 0 && f.getInt("max_length") <= 100)
            require(f.getString("type") == if (id == "contact") "tel" else "text")
            require(f.getJSONArray("render_targets").length() > 0)
            if (f.getBoolean("required")) required += id
            renderTargets[id] = (0 until f.getJSONArray("render_targets").length()).map { f.getJSONArray("render_targets").getString(it) }
            require(renderTargets.getValue(id) == expectedRenderTargets.getValue(id)) {
                "Destinations de rendu inattendues pour $id"
            }
        }
        require(merchant.getString("optional_empty").isNotBlank())
        require(merchant.getString("phone_policy").contains("ne pas supposer"))
        require(merchant.getString("price_policy").contains("ne pas inventer"))

        val capture = contract.getJSONObject("capture")
        val scenesArr = capture.getJSONArray("scenes")
        require(scenesArr.length() == 4)
        val sceneIds = (0 until scenesArr.length()).map { i ->
            val scene = scenesArr.getJSONObject(i)
            val id = "S${i + 1}"
            require(scene.getString("id") == id && scene.getInt("n") == i + 1 && scene.getInt("total") == 4)
            require(scene.getInt("secondes") == listOf(6, 7, 7, 7)[i])
            require(scene.getString("media") == "$id.mp4" && scene.getString("capture_slot") == "captures.$id")
            listOf("titre", "consigne", "question_relecture", "contexte", "example").forEach { require(scene.has(it)) }
            require(scene.getJSONArray("a_filmer").length() > 0 && scene.getJSONArray("a_eviter").length() > 0)
            id
        }
        require(capture.getInt("stable_screen_count") == 12)
        val declaredStates = capture.getJSONArray("screen_states")
        require((0 until declaredStates.length()).map { declaredStates.getString(it) } == states)
        val screens = capture.getJSONArray("screens")
        require(screens.length() == 12)
        val screenIds = (0 until screens.length()).map { i ->
            val s = screens.getJSONObject(i)
            val sceneIndex = i / 3
            val sceneId = sceneIds[sceneIndex]
            val state = states[i % 3]
            val next = if (i == 11) "T1_MONTAGE_STATUS"
                else "T1_CAPTURE_S${(i / 3) + if (i % 3 == 2) 2 else 1}_${states[(i + 1) % 3]}"
            val retake = if (i % 3 == 2) "T1_CAPTURE_${sceneId}_A_GUIDE" else null
            require(s.getInt("ordinal") == i + 1)
            require(s.getString("screen_id") == "T1_CAPTURE_${sceneId}_$state")
            require(s.getString("scene_id") == sceneId && s.getString("state") == state)
            require(s.getString("capture_slot") == "captures.$sceneId")
            require(s.getInt("duration_ms") == listOf(6, 7, 7, 7)[sceneIndex] * 1000)
            require(s.getString("next_screen") == next)
            if (retake == null) require(s.isNull("retake_screen")) else require(s.getString("retake_screen") == retake)
            s.getString("screen_id")
        }

        val renderer = contract.getJSONObject("renderer")
        require(renderer.getString("plan_path") == "ingenierie/plan.json")
        require(renderer.getString("plan_schema") == "vv.coiffure.plan/1.0")
        require(renderer.getInt("width") == 720 && renderer.getInt("height") == 1280)
        require(renderer.getInt("fps") == 30 && renderer.getInt("frames") == 900 && renderer.getInt("duration_s") == 30)
        require((0 until renderer.getJSONArray("requires_scenes").length()).map { renderer.getJSONArray("requires_scenes").getString(it) } == sceneIds)
        val bindings = renderer.getJSONObject("binding_fields")
        require(bindings.length() == binding.size && binding.all { (target, source) -> bindings.optString(target) == source })
        require(renderer.getBoolean("technical_scene_labels_in_video") == false)
        require(renderTargets.keys == fieldIds.toSet())

        val parsedPlan = BeautyT1PlanParser.parse(plan, contract)
        require(parsedPlan.templateId == PACKAGE_ID && parsedPlan.version == contract.getString("version"))
        return ValidatedContract(SOURCE_ID, PACKAGE_ID, contract.getString("version"), contract.getString("language"),
            fieldIds, required, sceneIds, screenIds, binding, parsedPlan, contract.toString())
    }

    /** Explicit speciality selection is metadata only; all variants resolve to the one package ID. */
    fun packageIdForSpeciality(label: String): String {
        require(label in specialities) { "Spécialité Beauté T1 inconnue: $label" }
        return PACKAGE_ID
    }

    /** Explicit historical session-ID bridge; COMMERCE-T2 is deliberately not an alias. */
    fun packageIdForSessionId(sessionTemplateId: String): String? = when (sessionTemplateId) {
        PACKAGE_ID -> PACKAGE_ID
        in specialitySessionIds -> PACKAGE_ID
        else -> null
    }

    fun isCompatiblePackageIdentity(packageId: String, sessionTemplateId: String): Boolean =
        packageIdForSessionId(sessionTemplateId) == packageId
}
