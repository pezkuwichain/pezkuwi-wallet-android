package io.novafoundation.nova.runtime.extrinsic.extensions

import io.novasama.substrate_sdk_android.runtime.RuntimeSnapshot
import io.novasama.substrate_sdk_android.runtime.definitions.types.composite.Struct
import io.novasama.substrate_sdk_android.runtime.definitions.types.generics.DefaultSignedExtensions
import io.novasama.substrate_sdk_android.runtime.definitions.types.skipAliases
import io.novasama.substrate_sdk_android.runtime.extrinsic.v5.transactionExtension.TransactionExtension
import io.novasama.substrate_sdk_android.runtime.extrinsic.v5.transactionExtension.extensions.ChargeTransactionPayment
import io.novasama.substrate_sdk_android.runtime.extrinsic.v5.transactionExtension.extensions.FixedValueTransactionExtension
import io.novasama.substrate_sdk_android.runtime.metadata.findSignedExtension
import java.math.BigInteger

/**
 * ChargeTransactionPayment whose value matches the shape the runtime declares.
 *
 * Upstream Substrate declares it as a single unnamed field
 * (`ChargeTransactionPayment<T>(#[codec(compact)] BalanceOf<T>)`), which the SDK
 * resolves to the bare compact, so the tip is passed as a number. Some runtimes
 * declare a named field instead (Polymesh mainnet since runtime 8.x:
 * `{ tip: Compact<u128> }`). The SDK then resolves the type to a [Struct], and
 * encoding a bare number into it fails with
 * "Failed to encode extension ChargeTransactionPayment", so no transaction or
 * fee estimate could be built for that chain.
 */
fun chargeTransactionPaymentFor(tip: BigInteger, runtime: RuntimeSnapshot): TransactionExtension {
    val name = DefaultSignedExtensions.CHECK_TX_PAYMENT
    val declared = runtime.metadata.extrinsic.findSignedExtension(name)?.includedInExtrinsic?.skipAliases()

    return if (declared is Struct && declared.mapping.keys == setOf(TIP_FIELD)) {
        FixedValueTransactionExtension(name = name, implicit = null, explicit = Struct.Instance(mapOf(TIP_FIELD to tip)))
    } else {
        ChargeTransactionPayment(tip)
    }
}

private const val TIP_FIELD = "tip"
