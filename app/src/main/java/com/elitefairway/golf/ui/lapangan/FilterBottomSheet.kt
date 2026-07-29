package com.elitefairway.golf.ui.lapangan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.BottomSheetFilterBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class FilterBottomSheet(
    private val initialSort: CourseSort,
    private val initialAvailability: AvailabilityFilter,
    private val listener: (CourseSort, AvailabilityFilter) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFilterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        restoreSelection()

        binding.applyButton.setOnClickListener {
            listener(readSort(), readAvailability())
            dismiss()
        }
        binding.resetButton.setOnClickListener {
            binding.chipAll.isChecked = true
            binding.chipSortRating.isChecked = true
        }
    }

    private fun restoreSelection() = with(binding) {
        when (initialAvailability) {
            AvailabilityFilter.ALL -> chipAll.isChecked = true
            AvailabilityFilter.AVAILABLE -> chipAvailable.isChecked = true
            AvailabilityFilter.FULL -> chipFull.isChecked = true
        }
        when (initialSort) {
            CourseSort.RATING -> chipSortRating.isChecked = true
            CourseSort.PRICE_LOW -> chipSortPriceLow.isChecked = true
            CourseSort.PRICE_HIGH -> chipSortPriceHigh.isChecked = true
        }
    }

    private fun readAvailability(): AvailabilityFilter = when (binding.availabilityChips.checkedChipId) {
        R.id.chipAvailable -> AvailabilityFilter.AVAILABLE
        R.id.chipFull -> AvailabilityFilter.FULL
        else -> AvailabilityFilter.ALL
    }

    private fun readSort(): CourseSort = when (binding.sortChips.checkedChipId) {
        R.id.chipSortPriceLow -> CourseSort.PRICE_LOW
        R.id.chipSortPriceHigh -> CourseSort.PRICE_HIGH
        else -> CourseSort.RATING
    }

    override fun getTheme(): Int = R.style.Theme_Golf_BottomSheet

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
