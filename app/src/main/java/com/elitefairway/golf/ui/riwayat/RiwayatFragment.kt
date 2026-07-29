package com.elitefairway.golf.ui.riwayat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitefairway.golf.R
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.model.BookingStatus
import com.elitefairway.golf.databinding.FragmentRiwayatBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.ui.adapter.RiwayatAdapter
import com.elitefairway.golf.util.showIf
import com.elitefairway.golf.util.snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout

import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RiwayatViewModel by viewModels { viewModelFactory() }

    private val adapter = RiwayatAdapter(
        onPrimaryAction = { booking ->
            val args = bundleOf("courseId" to booking.courseId)
            findNavController().navigate(R.id.action_riwayat_to_detail, args)
        },
        onLongPress = { booking -> confirmCancel(booking) }
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.historyRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.historyRecycler.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
        }

        binding.statusTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewModel.setStatusFilter(tabToStatus(tab.position))
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        viewModel.bookings.observe(viewLifecycleOwner) { bookings ->
            adapter.submitList(bookings)
            binding.emptyText.showIf(bookings.isEmpty())
        }
    }

    private fun tabToStatus(position: Int): BookingStatus? = when (position) {
        1 -> BookingStatus.CONFIRMED
        2 -> BookingStatus.PENDING
        3 -> BookingStatus.COMPLETED
        else -> null
    }

    private fun confirmCancel(booking: Booking) {
        if (BookingStatus.fromName(booking.status) == BookingStatus.CANCELLED) return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.cancel_booking)
            .setMessage(R.string.cancel_booking_confirm)
            .setNegativeButton(R.string.keep, null)
            .setPositiveButton(R.string.cancel_booking) { _, _ ->
                viewModel.cancelBooking(booking)
                binding.root.snackbar(getString(R.string.booking_cancelled))
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.historyRecycler.adapter = null
        _binding = null
    }
}
