package ru.netology.nework.ui.posts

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
import ru.netology.nework.databinding.FragmentMentionedUsersPickerBinding

class MentionedUsersPickerFragment : Fragment() {

    private var _binding: FragmentMentionedUsersPickerBinding? = null
    private val binding: FragmentMentionedUsersPickerBinding
        get() = _binding ?: error("FragmentMentionedUsersPickerBinding is null")

    private val selectedUsers = mutableSetOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentMentionedUsersPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupToolbar()
        setupAppBarMenu()
        readArguments()
        loadUsers()
    }

    private fun setupToolbar() {
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.choose_mentioned_users)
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
                            saveSelectedUsers()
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
        val selected = arguments?.getStringArray(ARG_SELECTED_USERS).orEmpty()
        selectedUsers.clear()
        selectedUsers.addAll(selected)
    }

    private fun loadUsers() {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.usersRepository.getUsers()
            }.onSuccess { users ->
                binding.usersContainer.removeAllViews()

                users.forEach { user ->
                    val login = "@${user.login}"

                    val checkBox = MaterialCheckBox(requireContext()).apply {
                        text = getString(
                            R.string.mentioned_user_item_format,
                            user.name,
                            login,
                        )
                        textSize = 16f
                        isChecked = login in selectedUsers
                        minHeight = resources.getDimensionPixelSize(
                            R.dimen.mentioned_user_item_min_height,
                        )
                        setPadding(
                            resources.getDimensionPixelSize(R.dimen.spacing_16),
                            resources.getDimensionPixelSize(R.dimen.spacing_8),
                            resources.getDimensionPixelSize(R.dimen.spacing_16),
                            resources.getDimensionPixelSize(R.dimen.spacing_8),
                        )

                        setOnCheckedChangeListener { _, isChecked ->
                            if (isChecked) {
                                selectedUsers.add(login)
                            } else {
                                selectedUsers.remove(login)
                            }
                        }
                    }

                    binding.usersContainer.addView(checkBox)
                }
            }.onFailure { error ->
                Log.e("MentionedUsersPickerFragment", "Mentioned users loading error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.users_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun saveSelectedUsers() {
        findNavController().previousBackStackEntry?.savedStateHandle?.set(
            KEY_MENTIONED_USERS,
            ArrayList(selectedUsers.toList()),
        )

        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_SELECTED_USERS = "selectedUsers"
        const val KEY_MENTIONED_USERS = "selectedMentionedUsers"
    }
}