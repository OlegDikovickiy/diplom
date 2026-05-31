package ru.netology.nework.ui.events

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.checkbox.MaterialCheckBox
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentSpeakersPickerBinding

class SpeakersPickerFragment : Fragment() {

    private var _binding: FragmentSpeakersPickerBinding? = null
    private val binding: FragmentSpeakersPickerBinding
        get() = _binding ?: error("FragmentSpeakersPickerBinding is null")

    private val selectedSpeakers = mutableSetOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSpeakersPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupToolbar()
        setupAppBarMenu()
        readArguments()
        loadSpeakers()
    }

    private fun setupToolbar() {
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.choose_speakers)
    }

    private fun setupAppBarMenu() {
        val menuHost: MenuHost = requireActivity()

        menuHost.addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_post_edit, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    return when (menuItem.itemId) {
                        R.id.save -> {
                            saveSelectedSpeakers()
                            true
                        }

                        else -> false
                    }
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED,
        )
    }

    private fun readArguments() {
        val selected = arguments?.getStringArray(ARG_SELECTED_SPEAKERS).orEmpty()
        selectedSpeakers.clear()
        selectedSpeakers.addAll(selected)
    }

    private fun loadSpeakers() {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.usersRepository.getUsers()
            }.onSuccess { users ->
                binding.speakersContainer.removeAllViews()

                users.forEach { user ->
                    val login = "@${user.login}"

                    val checkBox = MaterialCheckBox(requireContext()).apply {
                        text = getString(
                            R.string.mentioned_user_item_format,
                            user.name,
                            login,
                        )
                        textSize = 16f
                        isChecked = login in selectedSpeakers
                        minHeight = resources.getDimensionPixelSize(R.dimen.mentioned_user_item_min_height)
                        setPadding(
                            resources.getDimensionPixelSize(R.dimen.spacing_16),
                            resources.getDimensionPixelSize(R.dimen.spacing_8),
                            resources.getDimensionPixelSize(R.dimen.spacing_16),
                            resources.getDimensionPixelSize(R.dimen.spacing_8),
                        )

                        setOnCheckedChangeListener { _, isChecked ->
                            if (isChecked) {
                                selectedSpeakers.add(login)
                            } else {
                                selectedSpeakers.remove(login)
                            }
                        }
                    }

                    binding.speakersContainer.addView(checkBox)
                }
            }.onFailure { error ->
                Log.e("SpeakersPickerFragment", "Speakers loading error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.users_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun saveSelectedSpeakers() {
        findNavController().previousBackStackEntry?.savedStateHandle?.set(
            KEY_SPEAKERS,
            ArrayList(selectedSpeakers.toList()),
        )

        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_SELECTED_SPEAKERS = "selectedSpeakers"
        const val KEY_SPEAKERS = "selectedSpeakers"
    }
}