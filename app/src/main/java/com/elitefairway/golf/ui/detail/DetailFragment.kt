package com.elitefairway.golf.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitefairway.golf.R
import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.data.model.CourseFacility
import com.elitefairway.golf.databinding.FragmentDetailBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.ui.adapter.AvailableBayAdapter
import com.elitefairway.golf.ui.adapter.FacilityAdapter
import com.elitefairway.golf.ui.common.BaySlot
import com.elitefairway.golf.util.Formatters
import com.elitefairway.golf.util.loadCourseImage

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels { viewModelFactory() }

    private val courseId: Long by lazy { requireArguments().getLong(ARG_COURSE_ID) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.bayRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.facilityRecycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.bayRecycler.adapter = AvailableBayAdapter(sampleBays())

        binding.backButton.setOnClickListener { findNavController().popBackStack() }
        binding.bookNowButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_detail_to_booking,
                bundleOf(ARG_COURSE_ID to courseId)
            )
        }

        viewModel.course(courseId).observe(viewLifecycleOwner) { course ->
            course?.let { bindCourse(it) }
        }
    }

    private fun bindCourse(course: GolfCourse) = with(binding) {
        detailName.text = course.name
        detailRating.text = String.format(java.util.Locale.getDefault(), "%.1f", course.rating)
        detailDescription.text = course.description
        detailPrice.text = getString(
            R.string.per_hour_idr, Formatters.groupedNumber(course.pricePerHour)
        )
        detailDistance.text = String.format(
            java.util.Locale.getDefault(), "%.1f km", course.distanceKm
        )
        heroImage.loadCourseImage(course.imageUrl)

        val facilities = course.facilities.mapNotNull { CourseFacility.fromName(it) }
        facilityRecycler.adapter = FacilityAdapter(facilities)
    }

    private fun sampleBays(): List<BaySlot> = listOf(
        BaySlot("02:00 PM", "Bay 12", "Premium", isBooked = false),
        BaySlot("03:30 PM", "Bay 05", "Standard", isBooked = false),
        BaySlot("05:00 PM", "Bay 08",  "Standard", isBooked = false),
    )

    override fun onDestroyView() {
        super.onDestroyView()
        binding.bayRecycler.adapter = null
        binding.facilityRecycler.adapter = null
        _binding = null
    }

    private companion object {
        const val ARG_COURSE_ID = "courseId"
    }
}
