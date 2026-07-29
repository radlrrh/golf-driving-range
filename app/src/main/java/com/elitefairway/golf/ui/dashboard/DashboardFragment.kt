package com.elitefairway.golf.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.elitefairway.golf.R
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.databinding.FragmentDashboardBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.util.Formatters
import com.elitefairway.golf.util.hide
import com.elitefairway.golf.util.show
import com.elitefairway.golf.util.snackbar

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels { viewModelFactory() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupQuickActions()
        setupNavigation()
        observeViewModel()
        if (viewModel.isAdmin) {
        }
    }

    private fun setupQuickActions() = with(binding) {
        actionBooking.actionIcon.setImageResource(R.drawable.ic_calendar_month)
        actionBooking.actionLabel.setText(R.string.booking)
        actionLapangan.actionIcon.setImageResource(R.drawable.ic_golf)
        actionLapangan.actionLabel.setText(R.string.nav_lapangan)
        actionRiwayat.actionIcon.setImageResource(R.drawable.ic_history)
        actionRiwayat.actionLabel.setText(R.string.nav_booking)
        actionProfil.actionIcon.setImageResource(R.drawable.ic_person)
        actionProfil.actionLabel.setText(R.string.nav_profil)

        statCourses.statIcon.setImageResource(R.drawable.ic_golf)
        statCourses.statLabel.setText(R.string.total_lapangan)
        statBookings.statIcon.setImageResource(R.drawable.ic_calendar_month)
        statBookings.statLabel.text = if (viewModel.isAdmin) "All Bookings" else getString(R.string.total_booking)
        statRevenue.statIcon.setImageResource(R.drawable.ic_payments)
        statRevenue.statLabel.text = if (viewModel.isAdmin) "Global Revenue" else getString(R.string.total_revenue)
        
        if (viewModel.isAdmin) {
            offerCard.hide()
            bookFab.hide()
        }else {
            statRevenue.root.hide()
        }
    }

    private fun setupNavigation() = with(binding) {
        actionLapangan.root.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_lapangan)
        }
        offerBookButton.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_lapangan)
        }
        bookFab.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_lapangan)
        }
        actionBooking.root.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_lapangan)
        }
        actionRiwayat.root.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_riwayat)
        }
        actionProfil.root.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_profile)
        }
        notificationButton.setOnClickListener {
            root.snackbar(getString(R.string.notifications))
        }
    }

    private fun observeViewModel() {
        viewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.userNameText.text = name.ifBlank { getString(R.string.app_name) }
        }
        viewModel.stats.observe(viewLifecycleOwner) { stats ->
            binding.statCourses.statValue.text = stats.courseCount.toString()
            binding.statBookings.statValue.text = stats.bookingCount.toString()
            binding.statRevenue.statValue.text = Formatters.compactRupiah(stats.totalSpent)
        }
        viewModel.nextBooking.observe(viewLifecycleOwner) { booking ->
            bindNextBooking(booking)
        }
    }

    private fun bindNextBooking(booking: Booking?) = with(binding) {
        if (booking == null) {
            nextTeeCard.hide()
            emptyTeeText.show()
            return
        }
        nextTeeCard.show()
        emptyTeeText.hide()
        teeTimeText.text = Formatters.minutesToClock(booking.startMinutes)
        teeDateText.text = Formatters.dayDateLabel(booking.dateMillis)
        teeCourseText.text = booking.courseName
        teeBayText.text = booking.bayLabel
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
