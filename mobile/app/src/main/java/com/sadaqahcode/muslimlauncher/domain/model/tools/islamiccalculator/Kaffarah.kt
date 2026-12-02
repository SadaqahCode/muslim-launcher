package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

enum class KaffarahType {
    OATH,
    RAMADAN_INTERCOURSE,
}

enum class OathKaffarahFulfillment {
    FEEDING,
    CLOTHING,
    FASTING,
}

enum class FastingDurationUnit {
    DAY,
    LUNAR_MONTH,
}

sealed interface KaffarahInput {

    val type: KaffarahType
    val obligationConfirmed: ConditionStatus

    data class Oath(
        override val obligationConfirmed: ConditionStatus,

        val feedingAbility: ConditionStatus,
        val clothingAbility: ConditionStatus,
        val fastingAbility: ConditionStatus,

        val fulfillment: OathKaffarahFulfillment,

        val foodPerRecipient: FoodQuantity? = null,
        val estimatedFoodCostPerRecipient: MonetaryAmount? = null,
        val estimatedClothingCostPerRecipient: MonetaryAmount? = null,
    ) : KaffarahInput {

        override val type: KaffarahType
            get() = KaffarahType.OATH
    }

    data class RamadanIntercourse(
        override val obligationConfirmed: ConditionStatus,

        val fastingAbility: ConditionStatus,
        val feedingAbility: ConditionStatus,

        val foodPerRecipient: FoodQuantity? = null,
        val estimatedFoodCostPerRecipient: MonetaryAmount? = null,
    ) : KaffarahInput {

        override val type: KaffarahType
            get() = KaffarahType.RAMADAN_INTERCOURSE
    }
}

sealed interface KaffarahResult {

    val type: KaffarahType

    data class Feeding(
        override val type: KaffarahType,

        val recipientCount: Int,

        val foodPerRecipient: FoodQuantity?,
        val totalFoodQuantity: FoodQuantity?,

        val estimatedTotalCost: MonetaryAmount?,
    ) : KaffarahResult

    data class Clothing(
        override val type: KaffarahType,

        val recipientCount: Int,
        val estimatedTotalCost: MonetaryAmount?,
    ) : KaffarahResult

    data class Fasting(
        override val type: KaffarahType,

        val duration: Int,
        val unit: FastingDurationUnit,
        val consecutiveRequired: Boolean,
    ) : KaffarahResult
}