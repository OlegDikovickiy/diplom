package ru.netology.nework.ui.events

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentEventsBinding
import ru.netology.nework.model.Event

class EventsFragment : Fragment(R.layout.fragment_events) {

    private var _binding: FragmentEventsBinding? = null
    private val binding: FragmentEventsBinding
        get() = _binding ?: error("FragmentEventsBinding is null")

    private lateinit var adapter: EventsAdapter
    private var currentEvents: List<Event> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentEventsBinding.bind(view)

        adapter = EventsAdapter(
            events = emptyList(),
            isAuthenticated = AppSession.isAuthenticated,
            onEventClick = { event ->
                findNavController().navigate(
                    R.id.action_eventsFragment_to_eventDetailsFragment,
                    bundleOf("eventId" to event.id),
                )
            },
            onLikeClick = { event ->
                if (AppSession.isAuthenticated) {
                    likeEvent(event)
                } else {
                    showAuthRequiredDialog()
                }
            },
            onEditClick = { event ->
                findNavController().navigate(
                    R.id.action_eventsFragment_to_eventEditFragment,
                    bundleOf("eventId" to event.id),
                )
            },
            onRemoveClick = { event ->
                if (AppSession.isAuthenticated) {
                    removeEvent(event)
                } else {
                    showAuthRequiredDialog()
                }
            },
        )

        binding.eventsList.adapter = adapter

        binding.addEvent.setOnClickListener {
            if (AppSession.isAuthenticated) {
                findNavController().navigate(
                    R.id.action_eventsFragment_to_eventEditFragment,
                    bundleOf("eventId" to 0L),
                )
            } else {
                showAuthRequiredDialog()
            }
        }

        loadEvents()
    }

    private fun loadEvents() {
        binding.progress.isVisible = true
        binding.error.isVisible = false

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.eventsRepository.getEvents()
            }.onSuccess { events ->
                currentEvents = events
                showEvents(events)
            }.onFailure { error ->
                Log.e("EventsFragment", "Events loading error", error)

                currentEvents = emptyList()
                showEvents(emptyList())

                binding.error.isVisible = true
            }
        }
    }

    private fun likeEvent(event: Event) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.eventsRepository.likeEvent(event)
            }.onSuccess { updatedEvent ->
                currentEvents = currentEvents.map { currentEvent ->
                    if (currentEvent.id == updatedEvent.id) updatedEvent else currentEvent
                }

                showEvents(currentEvents)
            }.onFailure { error ->
                Log.e("EventsFragment", "Event like error", error)

                if (error is HttpException && error.code() == HTTP_UNAUTHORIZED) {
                    showAuthRequiredDialog()
                } else {
                    Toast.makeText(
                        requireContext(),
                        R.string.like_error,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }

    private fun removeEvent(event: Event) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.eventsRepository.removeEvent(event.id)
            }.onSuccess { events ->
                currentEvents = events
                showEvents(events)

                Toast.makeText(
                    requireContext(),
                    R.string.event_removed_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            }.onFailure { error ->
                Log.e("EventsFragment", "Event remove error", error)

                val messageRes = if (error is HttpException && error.code() == HTTP_UNAUTHORIZED) {
                    R.string.auth_required_title
                } else {
                    R.string.remove_error
                }

                Toast.makeText(
                    requireContext(),
                    messageRes,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun showEvents(events: List<Event>) {
        binding.progress.isVisible = false
        adapter.submitList(events)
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

        if (!::adapter.isInitialized) {
            return
        }

        adapter.setAuthenticated(AppSession.isAuthenticated)

        if (currentEvents.isNotEmpty()) {
            adapter.submitList(currentEvents)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
    }
}