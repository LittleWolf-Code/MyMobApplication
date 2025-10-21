package com.example.myapplication.classe

import kotlinx.serialization.Serializable

import kotlinx.serialization.KSerializer

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.*
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element

@Serializable
data class BookDetails(
    val authors: List<Author> = listOf(),
    val cover_edition: CoverEdition = CoverEdition(),
    val covers: List<Int> = listOf(),
    val created: Created = Created(),
    val description: Description = DescriptionString(""),
    val first_publish_date: String = "",
    val key: String = "",
    val last_modified: LastModified = LastModified(),
    val latest_revision: Int = 0,
    val links: List<Link> = listOf(),
    val revision: Int = 0,
    val subject_people: List<String> = listOf(),
    val subject_places: List<String> = listOf(),
    val subject_times: List<String> = listOf(),
    val subjects: List<String> = listOf(),
    val title: String = "",
    val type: TypeXX = TypeXX()
)
@Serializable
data class Author(
    val author: AuthorX = AuthorX(),
    val type: TypeXX = TypeXX()
)
@Serializable
data class CoverEdition(
    val key: String = ""
)
@Serializable
data class Created(
    val type: String = "",
    val value: String = ""
)

@Serializable
data class Excerpt(
    val author: AuthorX = AuthorX(),
    val comment: String = "",
    val excerpt: String = "",
    val pages: String = ""
)
@Serializable
data class LastModified(
    val type: String = "",
    val value: String = ""
)
@Serializable
data class Link(
    val title: String = "",
    val type: TypeXX = TypeXX(),
    val url: String = ""
)
@Serializable
data class TypeXX(
    val key: String = ""
)
@Serializable
data class AuthorX(
    val key: String = ""
)

// 1. L'interface principale avec l'annotation du sérialiseur personnalisé
@Serializable(with = FlexibleDescriptionSerializer::class)
sealed interface Description {
    // Une propriété commune pour extraire facilement la valeur texte
    val content: String
}

// 2. Implémentation pour le cas où c'est un OBJET (avec type et value)
@Serializable
data class DescriptionObject(
    val type: String = "",
    override val content: String = "" // Ici, 'value' est mappé à 'content'
) : Description

// 3. Implémentation pour le cas où c'est une CHAÎNE simple
@Serializable
data class DescriptionString(
    override val content: String
) : Description

// 4. Le sérialiseur personnalisé qui gère la logique
object FlexibleDescriptionSerializer : KSerializer<Description> {

    // Le descripteur est important pour que Kotlinx sache quoi chercher
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("FlexibleDescription") {
        element<String>("description")
    }

    override fun deserialize(decoder: Decoder): Description {
        // On récupère l'élément JSON brut
        val element = decoder.decodeSerializableValue(JsonElement.serializer())

        return when (element) {
            is JsonPrimitive -> {
                // CAS 1: C'est une primitive (donc une String simple)
                DescriptionString(element.content)
            }
            is JsonObject -> {
                // CAS 2: C'est un objet (comme {"type": "...", "value": "..."})
                // Nous allons ignorer 'type' et mapper 'value' à 'content' pour simplifier.
                val value = element["value"]?.jsonPrimitive?.content ?: ""
                DescriptionObject(
                    type = element["type"]?.jsonPrimitive?.content ?: "",
                    content = value
                )
            }
            else -> throw IllegalStateException("Format de description inattendu: $element")
        }
    }

    override fun serialize(encoder: Encoder, value: Description) {
        // La sérialisation n'est souvent pas nécessaire dans une app cliente, mais l'implémentation est requise
        when (value) {
            is DescriptionObject -> encoder.encodeSerializableValue(DescriptionObject.serializer(), value)
            is DescriptionString -> encoder.encodeString(value.content)
        }
    }
}