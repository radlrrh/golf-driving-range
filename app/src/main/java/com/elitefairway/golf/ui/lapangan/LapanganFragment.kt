package com.elitefairway.golf.ui.lapangan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitefairway.golf.databinding.FragmentLapanganBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.ui.adapter.LapanganAdapter
import com.elitefairway.golf.R
import com.elitefairway.golf.util.hide
import com.elitefairway.golf.util.showIf

class LapanganFragment : Fragment() {

    private var _binding: FragmentLapanganBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LapanganViewModel by viewModels { viewModelFactory() }

    private val courseAdapter = LapanganAdapter { course ->

        val navController = findNavController()

        if (navController.currentDestination?.id == R.id.lapanganFragment) {
            navController.navigate(
                R.id.action_lapangan_to_detail,
                bundleOf(ARG_COURSE_ID to course.id)
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLapanganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        setupSearch()
        setupFilter()
        setupRefresh()
        observeViewModel()
    }

    private fun setupRecycler() {
        binding.courseRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = courseAdapter
        }
    }

    private fun setupSearch() {
        binding.searchEditText.doAfterTextChanged { text ->
            viewModel.setQuery(text?.toString().orEmpty())
        }
    }

    private fun setupFilter() {
        binding.filterButton.setOnClickListener {
            FilterBottomSheet(
                initialSort = viewModel.currentSort,
                initialAvailability = viewModel.currentAvailability
            ) { sort, availability ->
                viewModel.applyFilters(sort, availability)
            }.show(childFragmentManager, "filter")
        }
    }

    private fun setupRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun observeViewModel() {
        viewModel.courses.observe(viewLifecycleOwner) { courses ->
            courseAdapter.submitList(courses)
            binding.emptyText.showIf(courses.isEmpty())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    private companion object {
        const val ARG_COURSE_ID = "courseId"
    }
}
