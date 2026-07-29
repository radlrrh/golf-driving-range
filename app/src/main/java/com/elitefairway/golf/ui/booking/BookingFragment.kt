package com.elitefairway.golf.ui.booking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.FragmentBookingBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.ui.adapter.DateAdapter
import com.elitefairway.golf.ui.adapter.TimeSlotAdapter
import com.elitefairway.golf.ui.common.DateItem
import com.elitefairway.golf.util.Formatters
import com.elitefairway.golf.util.Resource
import com.elitefairway.golf.util.snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar
import java.util.Locale

class BookingFragment : Fragment() {

    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookingViewModel by viewModels { viewModelFactory() }

    private val courseId: Long by lazy { requireArguments().getLong(ARG_COURSE_ID) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadCourse(courseId)
        setupToolbar()
        setupDateStrip()
        setupTimeGrid()
        setupDurationToggle()
        setupConfirm()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { findNavController().popBackStack() }
    }

    private fun setupDateStrip() {
        val dates = buildUpcomingDates()
        binding.dateRecycler.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = DateAdapter(dates) { item -> viewModel.selectDate(item.dateMillis) }
        }
    }

    private fun setupTimeGrid() {
        binding.timeRecycler.apply {
            layoutManager = GridLayoutManager(requireContext(), 4)
            adapter = TimeSlotAdapter(emptyList()) { minutes ->
                viewModel.selectStart(minutes)
            }
        }
    }

    private fun setupDurationToggle() {
        binding.durationToggle.check(binding.duration1.id)
        binding.durationToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val hours = when (checkedId) {
                binding.duration2.id -> 2
                binding.duration3.id -> 3
                else -> 1
            }
            viewModel.selectDuration(hours)
        }
    }

    private fun setupConfirm() {
        binding.confirmButton.setOnClickListener { viewModel.confirmBooking() }
    }

    private fun observeViewModel() {
        viewModel.total.observe(viewLifecycleOwner) { total ->
            binding.summaryTotal.text = Formatters.rupiah(total)
        }
        viewModel.course.observe(viewLifecycleOwner) { course ->
            course ?: return@observe
            binding.bookingCourseName.text = course.name
            binding.bookingCourseSubtitle.text = course.description
            binding.bookingRating.text = getString(
                R.string.reviews_format, course.rating, course.reviewCount
            )
        }
        viewModel.startMinutes.observe(viewLifecycleOwner) { updateSummary() }
        viewModel.durationHours.observe(viewLifecycleOwner) { updateSummary() }
        viewModel.selectedDate.observe(viewLifecycleOwner) { updateSummary() }
        
        viewModel.timeSlots.observe(viewLifecycleOwner) { slots ->
            (binding.timeRecycler.adapter as? TimeSlotAdapter)?.updateSlots(slots)
        }

        viewModel.bookingResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.confirmButton.isEnabled = false
                is Resource.Success -> {
                    binding.confirmButton.isEnabled = true
                    showSuccessDialog()
                }
                is Resource.Error -> {
                    binding.confirmButton.isEnabled = true
                    val message = if (result.message == BookingViewModel.ERROR_SLOT_TAKEN) {
                        viewModel.selectStart(-1)
                        getString(R.string.error_slot_taken)
                    } else {
                        getString(R.string.select_time_prompt)
                    }
                    binding.root.snackbar(message)
                }
            }
        }
    }

    private fun updateSummary() {
        val start = viewModel.startMinutes.value
        val date = viewModel.selectedDate.value ?: return
        val hours = viewModel.durationHours.value ?: 1
        binding.summaryDateTime.text = if (start == null) {
            getString(R.string.select_time_prompt)
        } else {
            Formatters.bookingDateTimeLabel(date, start, hours)
        }
    }

    private fun showSuccessDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.booking_success))
            .setMessage(binding.summaryDateTime.text)
            .setIcon(R.drawable.ic_check_circle)
            .setPositiveButton(R.string.view_details) { _, _ ->
                findNavController().navigate(R.id.action_booking_to_riwayat)
            }
            .setCancelable(false)
            .show()
    }

    private fun buildUpcomingDates(): List<DateItem> {
        val items = mutableListOf<DateItem>()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        repeat(DATE_RANGE) {
            val weekday = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH)
                ?: ""
            val dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString()
            items.add(DateItem(cal.timeInMillis, weekday, dayNumber))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return items
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.dateRecycler.adapter = null
        binding.timeRecycler.adapter = null
        _binding = null
    }

    private companion object {
        const val ARG_COURSE_ID = "courseId"
        const val DATE_RANGE = 14
    }
}
