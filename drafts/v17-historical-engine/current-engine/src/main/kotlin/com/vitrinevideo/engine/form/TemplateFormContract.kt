package com.vitrinevideo.engine.form

import org.json.JSONArray
import org.json.JSONObject

class TemplateFormValidationException(val code: String, message: String) : IllegalArgumentException(message)

data class TemplateFormVisibilityCondition(
    val key: String,
    val operator: String,
    val value: String? = null,
    val values: Set<String> = emptySet()
) {
    fun matches(responses: Map<String, String>): Boolean {
        val actual = responses[key].orEmpty()
        val expectedValues = if (values.isNotEmpty()) values else value?.let { setOf(it) }.orEmpty()
        return when (operator.trim().lowercase().replace('-', '_').replace(' ', '_')) {
            "non_blank", "not_blank", "present", "exists", "truthy" -> actual.isNotBlank()
            "blank", "is_blank", "empty", "falsy", "missing" -> actual.isBlank()
            "equals", "equal", "eq", "is", "==" -> value != null && actual == value
            "not_equals", "not_equal", "neq", "is_not", "!=" -> value != null && actual != value
            "one_of", "in", "any_of", "contains_any" -> expectedValues.isNotEmpty() && actual in expectedValues
            "not_one_of", "not_in", "none_of" -> expectedValues.isNotEmpty() && actual !in expectedValues
            "contains" -> value != null && actual.contains(value)
            "not_contains" -> value != null && !actual.contains(value)
            else -> false
        }
    }
}

data class TemplateFormGroup(
    val id: String,
    val label: String,
    val order: Int,
    val displayPhase: String = "main",
    val late: Boolean = false,
    val questionKeys: List<String> = emptyList(),
    val visibilityConditions: List<TemplateFormVisibilityCondition> = emptyList()
)

data class TemplateFormQuestion(
    val key: String,
    val prompt: String,
    val example: String,
    val required: Boolean,
    val valueType: String,
    val groupId: String? = null,
    val groupLabel: String? = null,
    val groupOrder: Int? = null,
    val displayPhase: String = "main",
    val late: Boolean = false,
    val visibilityConditions: List<TemplateFormVisibilityCondition> = emptyList()
)

data class TemplateFormVisibilityEvaluation(
    val visibleQuestionKeys: Set<String>,
    val visibleGroupIds: Set<String>,
    val requiredVisibleKeys: Set<String>,
    val questionVisibility: Map<String, Boolean>,
    val groupVisibility: Map<String, Boolean>,
    val unknownConditionKeys: Set<String> = emptySet()
)

data class TemplateFormSpec(
    val title: String,
    val questions: List<TemplateFormQuestion>,
    /** Ordered groups retained from the source JSON; questions are not flattened semantically. */
    val groups: List<TemplateFormGroup> = emptyList()
) {
    fun keys(): Set<String> = questions.map { it.key }.toSet()
    fun requiredKeys(): Set<String> = questions.filter { it.required }.map { it.key }.toSet()

    /**
     * Evaluates source-authored visibility against the exact merchant response map. Conditions
     * are executable contract, not presentation metadata: unknown references fail closed and
     * callers receive the visible required set used by the native job validator.
     */
    fun evaluateVisibility(responses: Map<String, String>): TemplateFormVisibilityEvaluation {
        val knownKeys = keys()
        val conditions = groups.flatMap { it.visibilityConditions } + questions.flatMap { it.visibilityConditions }
        val unknown = conditions.map { it.key }.filterNot { it in knownKeys }.toSet()
        if (unknown.isNotEmpty()) {
            throw TemplateFormValidationException(
                "FORM_VISIBILITY_UNKNOWN_KEY",
                "Condition de visibilité référence des champs inconnus: ${unknown.sorted().joinToString(", ")}"
            )
        }
        val groupVisibility = groups.associate { group ->
            group.id to group.visibilityConditions.all { it.matches(responses) }
        }
        val questionVisibility = questions.associate { question ->
            val groupVisible = question.groupId?.let { groupVisibility[it] } ?: true
            question.key to (groupVisible == true && question.visibilityConditions.all { it.matches(responses) })
        }
        val visibleQuestions = questionVisibility.filterValues { it }.keys
        val visibleGroups = groupVisibility.filterValues { it }.keys
        return TemplateFormVisibilityEvaluation(
            visibleQuestionKeys = visibleQuestions,
            visibleGroupIds = visibleGroups,
            requiredVisibleKeys = questions.filter { it.required && it.key in visibleQuestions }.map { it.key }.toSet(),
            questionVisibility = questionVisibility,
            groupVisibility = groupVisibility
        )
    }

    fun orderedQuestionsForDisplay(): List<TemplateFormQuestion> = questions.sortedWith(
        compareBy<TemplateFormQuestion> { it.groupOrder ?: Int.MAX_VALUE }
            .thenBy { it.late || it.displayPhase.lowercase() in setOf("late", "end", "final", "last") }
            .thenBy { questions.indexOf(it) }
    )

    /** Stable bridge payload for the WebView; it carries display metadata, never donor answers. */
    fun toDisplayJson(): JSONObject = JSONObject().apply {
        put("title", title)
        put("questions", JSONArray().apply {
            questions.forEach { question ->
                put(JSONObject().apply {
                    put("key", question.key)
                    put("prompt", question.prompt)
                    put("example", question.example)
                    put("required", question.required)
                    put("valueType", question.valueType)
                    question.groupId?.let { put("groupId", it) }
                    question.groupLabel?.let { put("groupLabel", it) }
                    question.groupOrder?.let { put("groupOrder", it) }
                    put("displayPhase", question.displayPhase)
                    put("late", question.late)
                    put("visibilityConditions", JSONArray().apply {
                        question.visibilityConditions.forEach { condition ->
                            put(JSONObject().apply {
                                put("key", condition.key)
                                put("operator", condition.operator)
                                condition.value?.let { put("value", it) }
                                put("values", JSONArray(condition.values.toList()))
                            })
                        }
                    })
                })
            }
        })
        put("groups", JSONArray().apply {
            groups.forEach { group ->
                put(JSONObject().apply {
                    put("id", group.id)
                    put("label", group.label)
                    put("order", group.order)
                    put("displayPhase", group.displayPhase)
                    put("late", group.late)
                    put("questionKeys", JSONArray(group.questionKeys))
                    put("visibilityConditions", JSONArray().apply {
                        group.visibilityConditions.forEach { condition ->
                            put(JSONObject().apply {
                                put("key", condition.key)
                                put("operator", condition.operator)
                                condition.value?.let { put("value", it) }
                                put("values", JSONArray(condition.values.toList()))
                            })
                        }
                    })
                })
            }
        })
    }
}

/**
 * Render-job structure contract. Merchant text bounds/patterns from historical package JSON
 * are intentionally ignored; only required keys, payload key shape, allowed keys and captures
 * constrain the render job.
 */
data class ConditionalResponseRule(
    val triggerKey: String,
    val requiredKey: String,
    val triggerWhenNonBlank: Boolean = true,
    val allowedValues: Set<String> = emptySet(),
    val requiredValue: String? = null
)

data class RenderJobSchemaConstraints(
    val expectedTemplateId: String?,
    val expectedTemplateVersion: String?,
    val requiredResponses: Set<String>,
    /** Legacy response-content constraints are intentionally not loaded/enforced; only presence is validated. */
    val responseMinLengths: Map<String, Int>,
    val allowedResponseKeys: Set<String>,
    val additionalResponsesAllowed: Boolean,
    val requiredSceneIds: List<String>,
    val sha256Regex: Regex,
    val expectedScreenNumbers: List<Int>,
    val responseMaxLengths: Map<String, Int> = emptyMap(),
    val responsePatterns: Map<String, Regex> = emptyMap(),
    val responsePayloadKey: String = "reponses",
    val capturesAsObject: Boolean = false,
    val captureUris: Map<String, String> = emptyMap(),
    val conditionalResponseRules: List<ConditionalResponseRule> = emptyList()
)

object TemplateFormParser {

    fun parseQuestions(rawJson: String): TemplateFormSpec {
        val trimmed = rawJson.trimStart()
        val questionRows = mutableListOf<TemplateFormQuestion>()
        val groups = linkedMapOf<String, MutableGroup>()

        fun addGroup(group: MutableGroup) {
            groups.putIfAbsent(group.id, group)
        }
        fun groupFor(id: String?, label: String?, order: Int, phase: String, late: Boolean, conditions: List<TemplateFormVisibilityCondition>): MutableGroup? {
            val cleanId = id?.trim().takeIf { !it.isNullOrBlank() } ?: return null
            val existing = groups[cleanId]
            if (existing != null) {
                if (existing.label.isBlank() && !label.isNullOrBlank()) existing.label = label
                existing.order = minOf(existing.order, order)
                existing.displayPhase = phase.ifBlank { existing.displayPhase }
                existing.late = existing.late || late
                if (conditions.isNotEmpty()) existing.visibilityConditions = conditions
                return existing
            }
            return MutableGroup(cleanId, label.orEmpty(), order, phase.ifBlank { "main" }, late, conditions).also(::addGroup)
        }
        fun addQuestion(
            field: JSONObject,
            prompt: String,
            defaultGroup: MutableGroup?,
            index: Int,
            keyName: String,
            exampleName: String,
            requiredName: String,
            typeName: String
        ) {
            val key = field.optString(keyName,
                field.optString("cle", field.optString("key", field.optString("name", "")))
            ).trim()
            if (key.isEmpty()) throw TemplateFormValidationException("FORM_INVALID_KEY", "Clé vide à l'index $index de form/questions.json")
            val metadata = displayMetadata(field, defaultGroup, index)
            val group = groupFor(
                metadata.groupId,
                metadata.groupLabel,
                metadata.groupOrder,
                metadata.displayPhase,
                metadata.late,
                metadata.visibilityConditions
            ) ?: defaultGroup
            val question = TemplateFormQuestion(
                key = key,
                prompt = prompt.ifBlank { field.optString("libelle", field.optString("label", key)) },
                example = field.optString(exampleName, field.optString("exemple", field.optString("example", ""))),
                required = field.optBoolean(requiredName, field.optBoolean("obligatoire", field.optBoolean("required", true))),
                valueType = field.optString(typeName, field.optString("type", "texte")),
                groupId = group?.id,
                groupLabel = group?.label,
                groupOrder = group?.order,
                displayPhase = metadata.displayPhase,
                late = metadata.late,
                visibilityConditions = metadata.visibilityConditions
            )
            questionRows += question
            group?.questionKeys?.add(key)
        }

        when {
            trimmed.startsWith("[") -> {
                val rows = JSONArray(rawJson)
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i)
                    val order = row.optInt("numero", i + 1)
                    val prompt = row.optString("question", row.optString("title", ""))
                    val metadata = displayMetadata(row, null, order - 1)
                    val group = groupFor(
                        metadata.groupId ?: "group-$order",
                        metadata.groupLabel ?: prompt,
                        order,
                        metadata.displayPhase,
                        metadata.late || order == rows.length() || prompt.contains("termine", ignoreCase = true),
                        metadata.visibilityConditions
                    )
                    val fields = row.optJSONArray("champs") ?: row.optJSONArray("fields") ?: JSONArray()
                    for (j in 0 until fields.length()) {
                        addQuestion(fields.getJSONObject(j), prompt, group, j, "cle", "exemple", "obligatoire", "type")
                    }
                }
            }
            else -> {
                val root = JSONObject(rawJson)
                val title = root.optString("titre", root.optString("title", "")).ifBlank { "Formulaire gabarit" }
                val rootGroups = root.optJSONArray("groups") ?: root.optJSONArray("groupes")
                if (rootGroups != null) {
                    for (i in 0 until rootGroups.length()) {
                        val groupJson = rootGroups.getJSONObject(i)
                        val groupMeta = displayMetadata(groupJson, null, i)
                        val group = groupFor(
                            groupMeta.groupId ?: groupJson.optString("id", "group-${i + 1}"),
                            groupMeta.groupLabel ?: groupJson.optString("label", groupJson.optString("titre", "")),
                            groupJson.optInt("order", i + 1),
                            groupMeta.displayPhase,
                            groupMeta.late,
                            groupMeta.visibilityConditions
                        )
                        val fields = groupJson.optJSONArray("fields") ?: groupJson.optJSONArray("champs") ?: groupJson.optJSONArray("questions") ?: JSONArray()
                        for (j in 0 until fields.length()) {
                            val field = fields.getJSONObject(j)
                            addQuestion(field, field.optString("question", field.optString("label", "")), group, j, "id", "example", "required", "type")
                        }
                    }
                }
                root.optJSONArray("fields")?.let { fields ->
                    if (fields.length() == 0) throw TemplateFormValidationException("FORM_EMPTY_QUESTIONS", "Aucune question définie dans fields")
                    for (i in 0 until fields.length()) {
                        val field = fields.getJSONObject(i)
                        addQuestion(field, field.optString("question", field.optString("label", "")), null, i, "id", "example", "required", "type")
                    }
                }
                if (questionRows.isEmpty() && !root.has("champs") && !root.has("questions")) {
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = root.opt(key)
                        if (value is String) {
                            questionRows += TemplateFormQuestion(key, value, "", true, "texte")
                        }
                    }
                }
                if (questionRows.isEmpty()) {
                    val arr = root.optJSONArray("champs") ?: root.optJSONArray("questions")
                        ?: throw TemplateFormValidationException("FORM_MISSING_QUESTIONS", "Tableau 'champs'/'questions' absent de form/questions.json")
                    if (arr.length() == 0) throw TemplateFormValidationException("FORM_EMPTY_QUESTIONS", "Aucune question définie dans form/questions.json")
                    for (i in 0 until arr.length()) {
                        val q = arr.getJSONObject(i)
                        addQuestion(q, q.optString("question", q.optString("label", "")), null, i, "cle", "exemple", "obligatoire", "type")
                    }
                }
                return TemplateFormSpec(title, questionRows, finalizeGroups(groups))
            }
        }
        if (questionRows.isEmpty()) throw TemplateFormValidationException("FORM_EMPTY_QUESTIONS", "Aucune question définie dans form/questions.json")
        return TemplateFormSpec(
            title = "Formulaire gabarit",
            questions = questionRows,
            groups = finalizeGroups(groups)
        )
    }

    private data class MutableGroup(
        val id: String,
        var label: String,
        var order: Int,
        var displayPhase: String,
        var late: Boolean,
        var visibilityConditions: List<TemplateFormVisibilityCondition>,
        val questionKeys: MutableList<String> = mutableListOf()
    )

    private data class DisplayMetadata(
        val groupId: String?,
        val groupLabel: String?,
        val groupOrder: Int,
        val displayPhase: String,
        val late: Boolean,
        val visibilityConditions: List<TemplateFormVisibilityCondition>
    )

    private fun displayMetadata(field: JSONObject, inherited: MutableGroup?, index: Int): DisplayMetadata {
        val groupObj = field.optJSONObject("group") ?: field.optJSONObject("groupe")
        val groupId = field.optString("group_id", field.optString("groupe_id", "")).orEmpty()
            .ifBlank { groupObj?.optString("id", "").orEmpty() }
            .ifBlank { inherited?.id.orEmpty() }
        val groupLabel = field.optString("group_label", field.optString("groupe_label", "")).orEmpty()
            .ifBlank { groupObj?.optString("label", "").orEmpty() }
            .ifBlank { inherited?.label.orEmpty() }
        val groupOrder = field.optInt("group_order", field.optInt("groupe_order", inherited?.order ?: index + 1))
        val phase = field.optString("display_phase", field.optString("phase", "")).orEmpty()
            .ifBlank { field.optString("affichage", "").orEmpty() }
            .ifBlank { groupObj?.optString("display_phase", "").orEmpty() }
            .ifBlank { inherited?.displayPhase.orEmpty().ifBlank { "main" } }
        val late = field.optBoolean("late", field.optBoolean("tardif", false)) ||
            field.optBoolean("late_display", false) ||
            field.optString("position", "").lowercase() in setOf("late", "end", "final", "last") ||
            phase.lowercase() in setOf("late", "end", "final", "last") || inherited?.late == true
        return DisplayMetadata(
            groupId = groupId.ifBlank { null },
            groupLabel = groupLabel.ifBlank { null },
            groupOrder = groupOrder,
            displayPhase = phase.ifBlank { if (late) "late" else "main" },
            late = late,
            visibilityConditions = parseVisibilityConditions(field)
                .ifEmpty { inherited?.visibilityConditions.orEmpty() }
        )
    }

    private fun parseVisibilityConditions(field: JSONObject): List<TemplateFormVisibilityCondition> {
        val raw: Any? = field.opt("visibility")
            .takeUnless { it == JSONObject.NULL }
            ?: field.opt("conditions").takeUnless { it == JSONObject.NULL }
            ?: field.opt("visible_if").takeUnless { it == JSONObject.NULL }
        if (raw == null) return emptyList()
        fun one(obj: JSONObject): TemplateFormVisibilityCondition? {
            val key = obj.optString("key", obj.optString("field", obj.optString("cle", ""))).trim()
            if (key.isBlank()) return null
            val values = (obj.optJSONArray("one_of") ?: obj.optJSONArray("values"))
                ?.let { arr -> (0 until arr.length()).map { arr.getString(it) }.toSet() }
                .orEmpty()
            val value = obj.optString("value", obj.optString("equals", "")).ifBlank { null }
            return TemplateFormVisibilityCondition(
                key = key,
                operator = obj.optString(
                    "operator",
                    obj.optString("op", when {
                        values.isNotEmpty() -> "one_of"
                        value != null -> "equals"
                        else -> "non_blank"
                    })
                ),
                value = value,
                values = values
            )
        }
        return when (raw) {
            is JSONObject -> listOfNotNull(one(raw))
            is JSONArray -> (0 until raw.length()).mapNotNull { raw.optJSONObject(it)?.let(::one) }
            is String -> listOf(TemplateFormVisibilityCondition(raw, "non_blank"))
            else -> emptyList()
        }
    }

    private fun finalizeGroups(groups: Map<String, MutableGroup>): List<TemplateFormGroup> =
        groups.values.sortedBy { it.order }.map {
            TemplateFormGroup(
                id = it.id,
                label = it.label,
                order = it.order,
                displayPhase = it.displayPhase,
                late = it.late,
                questionKeys = it.questionKeys.toList(),
                visibilityConditions = it.visibilityConditions
            )
        }

    fun parseRenderJobSchema(rawJson: String): RenderJobSchemaConstraints {
        val root = JSONObject(rawJson)
        val props = root.optJSONObject("properties") ?: JSONObject()

        val expectedTemplateId = props.optJSONObject("template_id")?.optString("const", "")?.ifBlank { null }
        val expectedTemplateVersion = props.optJSONObject("template_version")?.optString("const", "")?.ifBlank { null }

        val payloadKey = if (props.has("merchant_payload")) "merchant_payload" else "reponses"
        val repObj = props.optJSONObject(payloadKey) ?: JSONObject()
        val reqRepArr = repObj.optJSONArray("required") ?: JSONArray()
        val requiredResponses = (0 until reqRepArr.length()).map { reqRepArr.getString(it) }.toSet()

        val repProps = repObj.optJSONObject("properties") ?: JSONObject()
        val allowedKeys = mutableSetOf<String>()
        val repIter = repProps.keys()
        while (repIter.hasNext()) {
            // Merchant-provided strings are free text. Don't even compile legacy `pattern`
            // expressions or load legacy content length bounds; required/payload shape below
            // are the only response contract checks performed by the app.
            allowedKeys += repIter.next()
        }
        val additionalAllowed = repObj.optBoolean("additionalProperties", true)

        val capturesObj = props.optJSONObject("captures") ?: JSONObject()
        val capturesAsObject = capturesObj.has("properties")
        val capProps = if (capturesAsObject) capturesObj.optJSONObject("properties") ?: JSONObject()
            else capturesObj.optJSONObject("items")?.optJSONObject("properties") ?: JSONObject()
        val sceneEnumArr = capProps.optJSONObject("scene")?.optJSONArray("enum") ?: JSONArray()
        val requiredCaptureArr = capturesObj.optJSONArray("required") ?: JSONArray()
        val requiredScenes = if (sceneEnumArr.length() > 0) (0 until sceneEnumArr.length()).map { sceneEnumArr.getString(it) }
            else if (requiredCaptureArr.length() > 0) (0 until requiredCaptureArr.length()).map { requiredCaptureArr.getString(it) }
            else emptyList()
        val captureUris = mutableMapOf<String, String>()
        var shaPattern = capProps.optJSONObject("sha256")?.optString("pattern", "") ?: ""
        val capKeyIter = capProps.keys()
        while (capKeyIter.hasNext()) {
            val scene = capKeyIter.next()
            val sceneProps = capProps.optJSONObject(scene)?.optJSONObject("properties") ?: continue
            sceneProps.optJSONObject("uri")?.optString("const", "")?.takeIf { it.isNotBlank() }?.let { captureUris[scene] = it }
            if (shaPattern.isBlank()) shaPattern = sceneProps.optJSONObject("sha256")?.optString("pattern", "") ?: ""
        }
        if (shaPattern.isBlank()) shaPattern = "^[0-9a-f]{64}$"

        val ecransProp = props.optJSONObject("ecrans")
        val ecransEnum = ecransProp?.optJSONObject("items")?.optJSONArray("enum") ?: JSONArray()
        val expectedScreens = if (ecransEnum.length() > 0) {
            (0 until ecransEnum.length()).map { ecransEnum.getInt(it) }
        } else {
            val minScreens = ecransProp?.optInt("minItems", 0) ?: 0
            if (minScreens > 0) (1..minScreens).toList() else emptyList()
        }

        val conditionalRules = root.optJSONArray("x-vitrine-conditional-responses")?.let { rules ->
            (0 until rules.length()).map { index ->
                val rule = rules.getJSONObject(index)
                val condition = rule.getJSONObject("if")
                val then = rule.getJSONObject("then")
                val allowed = then.optJSONArray("one_of")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() }.orEmpty()
                ConditionalResponseRule(
                    triggerKey = condition.getString("key"),
                    requiredKey = then.getString("key"),
                    triggerWhenNonBlank = condition.optBoolean("non_blank", false),
                    allowedValues = allowed,
                    requiredValue = then.optString("equals", "").ifBlank { null }
                )
            }
        }.orEmpty()
        return RenderJobSchemaConstraints(
            expectedTemplateId = expectedTemplateId,
            expectedTemplateVersion = expectedTemplateVersion,
            requiredResponses = requiredResponses,
            responseMinLengths = emptyMap(),
            allowedResponseKeys = allowedKeys,
            additionalResponsesAllowed = additionalAllowed,
            requiredSceneIds = requiredScenes,
            sha256Regex = Regex(shaPattern),
            expectedScreenNumbers = expectedScreens,
            responseMaxLengths = emptyMap(),
            responsePatterns = emptyMap(),
            responsePayloadKey = payloadKey,
            capturesAsObject = capturesAsObject,
            captureUris = captureUris,
            conditionalResponseRules = conditionalRules
        )
    }
}
