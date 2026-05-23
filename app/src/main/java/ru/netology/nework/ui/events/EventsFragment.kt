package ru.netology.nework.ui.events

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentEventsBinding

class EventsFragment : Fragment(R.layout.fragment_events) {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: EventsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentEventsBinding.bind(view)

        adapter = EventsAdapter(
            events = FakeRepository.events,
            isAuthenticated = AppSession.isAuthenticated,
            onEventClick = { event ->
                findNavController().navigate(
                    R.id.action_eventsFragment_to_eventDetailsFragment,
                    bundleOf("eventId" to event.id),
                )
            },
            onLikeClick = { event ->
                if (AppSession.isAuthenticated) {
                    adapter.submitList(FakeRepository.likeEvent(event.id))
                } else {
                    showAuthRequiredDialog()
                }
            },
            onEditClick = { event ->
                adapter.submitList(FakeRepository.editEvent(event.id))
                Toast.makeText(
                    requireContext(),
                    R.string.event_edited_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onRemoveClick = { event ->
                adapter.submitList(FakeRepository.removeEvent(event.id))
                Toast.makeText(
                    requireContext(),
                    R.string.event_removed_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            },
        )

        binding.eventsList.adapter = adapter

        binding.addEvent.setOnClickListener {
            if (AppSession.isAuthenticated) {
                adapter.submitList(FakeRepository.addTestEvent())
                Toast.makeText(
                    requireContext(),
                    R.string.event_added_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                showAuthRequiredDialog()
            }
        }
    }

    private fun showAuthRequiredDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.auth_required_title)
            .setMessage(R.string.auth_required_event_message)
            .setPositiveButton(R.string.sign_in) { _, _ ->
                findNavController().navigate(R.id.signInFragment)
            }
            .setNegativeButton(R.string.sign_up) { _, _ ->
                findNavController().navigate(R.id.signUpFragment)
            }
            .setNeutralButton(R.string.cancel, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        adapter.setAuthenticated(AppSession.isAuthenticated)
        adapter.submitList(FakeRepository.events)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}