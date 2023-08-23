package com.mnasat.nashmi.courier.presentation.finance

fun main(args: Array<String>) {
    twoSum(intArrayOf(2, 7, 11, 15), 9)
}

fun twoSum(nums: IntArray, target: Int): IntArray {
    var result = intArrayOf()
    nums.forEachIndexed { index, num ->
        if (nums[index] + nums[index + 1] == target && index+1 <nums.size) {
            result = intArrayOf(index, index)
            return result
        }
    }
    return result
}
