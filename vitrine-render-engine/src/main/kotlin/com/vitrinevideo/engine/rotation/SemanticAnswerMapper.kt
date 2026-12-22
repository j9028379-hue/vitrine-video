package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.form.TemplateFormSpec
import java.util.Locale

/**
 * Maps only fields that really exist in a package form to optional semantic roles.
 * It never creates a response and it never changes the target form contract.
 */
data class SemanticAnswerMap(
    val targetTemplateId: String,
    val valuesByRole: Map<String, String>,
    val sourceKeysByRole: Map<String, String>,
    val unmappedRoles: Set<String>
) {
    fun value(role: String): String? = valuesByRole[role]?.takeIf { it.isNotBlank() }
    fun key(role: String): String? = sourceKeysByRole[role]
}

object SemanticAnswerMapper {
    private val roleAliases: Map<String, Set<String>> = mapOf(
        "merchant_name" to setOf("nom", "nom_commerce", "nom_activite", "nom_du_commerce", "salon", "etablissement"),
        "business_name" to setOf("nom", "nom_commerce", "nom_activite", "salon", "restaurant", "etablissement"),
        "product_or_service" to setOf("produit", "plat", "service", "prestation", "article", "offre_nom", "produit_ou_service"),
        "offer" to setOf("offre", "formule", "combo", "promotion", "avantage", "prix_promo"),
        "price" to setOf("prix", "tarif", "prix_avant", "prix_apres", "montant"),
        "promotion" to setOf("promotion", "remise", "reduction", "offre"),
        "description" to setOf("description", "demonstration", "details", "detail", "texte"),
        "benefit" to setOf("benefice", "avantage", "resultat", "interet"),
        "location" to setOf("adresse", "ville", "quartier", "lieu", "localisation"),
        "neighborhood" to setOf("quartier", "zone", "ville"),
        "whatsapp" to setOf("whatsapp", "contact", "telephone", "phone", "numero"),
        "phone" to setOf("telephone", "phone", "numero", "whatsapp", "contact"),
        "booking_instruction" to setOf("reservation", "booking", "prise_de_rendez_vous", "rendez_vous", "instruction"),
        "specialty" to setOf("specialite", "metier", "type_service", "activite") ,
        "call_to_action" to setOf("appel_action", "cta", "action", "contact", "whatsapp")
    )

    /** Returns roles backed by actual target [responses] and actual form keys only. */
    fun map(
        targetTemplateId: String,
        form: TemplateFormSpec,
        responses: Map<String, String>
    ): SemanticAnswerMap {
        val keys = form.questions.map { it.key }
        val normalized = keys.associateBy { normalize(it) }
        val values = linkedMapOf<String, String>()
        val sourceKeys = linkedMapOf<String, String>()
        val unmapped = linkedSetOf<String>()
        for ((role, aliases) in roleAliases) {
            val actualKey = aliases.asSequence()
                .map { normalized[normalize(it)] }
                .filterNotNull()
                .firstOrNull()
            if (actualKey == null) {
                unmapped += role
            } else {
                sourceKeys[role] = actualKey
                values[role] = responses[actualKey].orEmpty()
            }
        }
        return SemanticAnswerMap(targetTemplateId, values, sourceKeys, unmapped)
    }

    /** Finds a role for a real form key; labels are used only as a conservative hint. */
    fun roleFor(key: String, prompt: String = ""): String? {
        val normalizedKey = normalize(key)
        roleAliases.entries.firstOrNull { (_, aliases) -> normalizedKey in aliases }?.let { return it.key }
        val text = normalize("$key $prompt")
        return when {
            listOf("prix", "tarif", "montant").any(text::contains) -> "price"
            listOf("quartier", "ville", "adresse", "lieu").any(text::contains) -> "location"
            listOf("whatsapp", "telephone", "numero", "contact").any(text::contains) -> "whatsapp"
            listOf("salon", "commerce", "restaurant", "activite").any(text::contains) -> "business_name"
            listOf("produit", "plat", "service", "prestation").any(text::contains) -> "product_or_service"
            listOf("offre", "formule", "combo", "promotion").any(text::contains) -> "offer"
            listOf("description", "demonstration", "details", "avantage").any(text::contains) -> "description"
            else -> null
        }
    }

    private fun normalize(value: String): String = value
        .trim()
        .lowercase(Locale.ROOT)
        .replace('é', 'e')
        .replace('è', 'e')
        .replace('ê', 'e')
        .replace('ë', 'e')
        .replace('à', 'a')
        .replace('â', 'a')
        .replace('î', 'i')
        .replace('ï', 'i')
        .replace('ô', 'o')
        .replace('ù', 'u')
        .replace('û', 'u')
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
}
