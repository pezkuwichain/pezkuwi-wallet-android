package io.novafoundation.nova.runtime.multiNetwork.runtime.types.custom

import io.novasama.substrate_sdk_android.runtime.definitions.registry.TypePresetBuilder
import io.novasama.substrate_sdk_android.runtime.definitions.types.Type
import io.novasama.substrate_sdk_android.runtime.definitions.v14.typeMapping.PathMatchTypeMapping.Replacement.AliasTo
import io.novasama.substrate_sdk_android.runtime.definitions.v14.typeMapping.SiTypeMapping
import io.novasama.substrate_sdk_android.runtime.metadata.v14.PortableType
import io.novasama.substrate_sdk_android.runtime.metadata.v14.path
import io.novasama.substrate_sdk_android.runtime.metadata.v14.type
import io.novasama.substrate_sdk_android.scale.EncodableStruct

/**
 * Maps `RuntimeCall` / `RuntimeEvent` to GenericCall / GenericEvent even when the runtime's
 * metadata contains more than one type with that path.
 *
 * TypesParserV14 only names a type after its path when the path is unique; otherwise the name
 * falls back to the numeric type id. The SDK's `*.RuntimeCall` path-match then never matches,
 * because it matches the name, so those copies are parsed as plain enums and any call that
 * nests calls (e.g. `Utility.batch`'s `Vec<RuntimeCall>`) fails to encode.
 *
 * Westend relay and Westend Asset Hub (spec 1027001) expose two identical
 * `westend_runtime::RuntimeCall` types; Polkadot/Kusama (spec 2007002) and Pezkuwi chains do not
 * yet. Chains built on the same newer polkadot-sdk will.
 *
 * Only types whose name fell back to an id are touched, so chains with a unique RuntimeCall keep
 * the SDK's default resolution.
 */
class DuplicatePathRuntimeCallTypeMapping : SiTypeMapping {

    private val callAlias = AliasTo("GenericCall")
    private val eventAlias = AliasTo("GenericEvent")

    override fun map(
        originalDefinition: EncodableStruct<PortableType>,
        suggestedTypeName: String,
        typesBuilder: TypePresetBuilder
    ): Type<*>? {
        if (!suggestedTypeName.all(Char::isDigit)) return null

        val replacement = when (originalDefinition.type.path.lastOrNull()) {
            "RuntimeCall" -> callAlias
            "RuntimeEvent" -> eventAlias
            else -> return null
        }

        return replacement.create(suggestedTypeName, typesBuilder)
    }
}
