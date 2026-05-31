package ru.netology.nework.ui.users

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentUserDetailsBinding
import ru.netology.nework.model.Job
import ru.netology.nework.model.Post
import ru.netology.nework.model.User
import ru.netology.nework.ui.posts.PostsAdapter

class UserDetailsFragment : Fragment(R.layout.fragment_user_details) {

    private var _binding: FragmentUserDetailsBinding? = null
    private val binding: FragmentUserDetailsBinding
        get() = _binding ?: error("FragmentUserDetailsBinding is null")

    private lateinit var wallAdapter: PostsAdapter
    private lateinit var jobsAdapter: JobsAdapter

    private var userId: Long = DEFAULT_USER_ID
    private var currentUser: User? = null
    private var currentPosts: List<Post> = emptyList()
    private var currentJobs: List<Job> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentUserDetailsBinding.bind(view)

        userId = requireArguments().getLong(ARG_USER_ID, DEFAULT_USER_ID)

        wallAdapter = PostsAdapter(
            posts = emptyList(),
            isAuthenticated = AppSession.isAuthenticated,
            onPostClick = { post ->
                findNavController().navigate(
                    R.id.action_userDetailsFragment_to_postDetailsFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onLikeClick = { post ->
                if (AppSession.isAuthenticated) {
                    likePost(post)
                } else {
                    Toast.makeText(
                        requireContext(),
                        R.string.auth_required_title,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
            onEditClick = { post ->
                findNavController().navigate(
                    R.id.action_userDetailsFragment_to_postEditFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onRemoveClick = { post ->
                if (AppSession.isAuthenticated) {
                    removePost(post)
                } else {
                    Toast.makeText(
                        requireContext(),
                        R.string.auth_required_title,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
        )

        jobsAdapter = JobsAdapter(
            jobs = emptyList(),
        )

        binding.wallList.layoutManager = LinearLayoutManager(requireContext())
        binding.jobsList.layoutManager = LinearLayoutManager(requireContext())

        binding.wallList.adapter = wallAdapter
        binding.jobsList.adapter = jobsAdapter

        binding.tabs.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    when (tab.position) {
                        TAB_WALL -> showWall()
                        TAB_JOBS -> showJobs()
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab) = Unit

                override fun onTabReselected(tab: TabLayout.Tab) = Unit
            },
        )

        loadUserDetails()
    }

    private fun loadUserDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            val user = runCatching {
                NetworkProvider.usersRepository.getUserById(userId)
            }.onFailure { error ->
                Log.e("UserDetailsFragment", "User loading error", error)
            }.getOrNull()

            if (user == null) {
                showUserNotFound()
                return@launch
            }

            currentUser = user
            renderUser(user)

            currentPosts = runCatching {
                NetworkProvider.postsRepository.getPosts()
                    .filter { post ->
                        post.author == user.name
                    }
            }.onFailure { error ->
                Log.e("UserDetailsFragment", "User wall loading error", error)
            }.getOrDefault(emptyList())

            currentJobs = runCatching {
                NetworkProvider.jobsRepository.getJobsByUserId(user.id)
            }.onFailure { error ->
                Log.e("UserDetailsFragment", "User jobs loading error", error)
            }.getOrDefault(emptyList())

            if (binding.jobsList.isVisible) {
                showJobs()
            } else {
                showWall()
            }
        }
    }

    private fun renderUser(user: User) {
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.user_appbar_title_format, user.name, user.login)

        binding.name.text = user.name
        binding.login.text = getString(R.string.user_login_format, user.login)

        binding.header.visibility = View.VISIBLE
        binding.tabs.visibility = View.VISIBLE
    }

    private fun showUserNotFound() {
        binding.empty.text = getString(R.string.user_not_found)
        binding.empty.visibility = View.VISIBLE
        binding.header.visibility = View.GONE
        binding.tabs.visibility = View.GONE
        binding.wallList.visibility = View.GONE
        binding.jobsList.visibility = View.GONE
    }

    private fun likePost(post: Post) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.likePost(post)
            }.onSuccess { updatedPost ->
                currentPosts = currentPosts.map { currentPost ->
                    if (currentPost.id == updatedPost.id) {
                        updatedPost
                    } else {
                        currentPost
                    }
                }

                wallAdapter.submitList(currentPosts)
            }.onFailure { error ->
                Log.e("UserDetailsFragment", "Post like error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.like_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun removePost(post: Post) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.removePost(post.id)
            }.onSuccess {
                currentPosts = currentPosts.filter { currentPost ->
                    currentPost.id != post.id
                }

                wallAdapter.submitList(currentPosts)
                updateEmptyState()

                Toast.makeText(
                    requireContext(),
                    R.string.post_removed_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            }.onFailure { error ->
                Log.e("UserDetailsFragment", "Post remove error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.remove_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun showWall() {
        binding.wallList.visibility = View.VISIBLE
        binding.jobsList.visibility = View.GONE

        wallAdapter.submitList(currentPosts)
        updateEmptyState()
    }

    private fun showJobs() {
        binding.wallList.visibility = View.GONE
        binding.jobsList.visibility = View.VISIBLE

        jobsAdapter.submitList(currentJobs)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        val isWallSelected = binding.wallList.isVisible
        val wallIsEmpty = currentPosts.isEmpty()
        val jobsAreEmpty = currentJobs.isEmpty()

        binding.empty.visibility = when {
            isWallSelected && wallIsEmpty -> View.VISIBLE
            !isWallSelected && jobsAreEmpty -> View.VISIBLE
            else -> View.GONE
        }

        binding.empty.text = if (isWallSelected) {
            getString(R.string.no_user_posts)
        } else {
            getString(R.string.no_user_jobs)
        }
    }

    override fun onResume() {
        super.onResume()

        if (!::wallAdapter.isInitialized || !::jobsAdapter.isInitialized) {
            return
        }

        wallAdapter.setAuthenticated(AppSession.isAuthenticated)
        loadUserDetails()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_USER_ID = "userId"
        const val DEFAULT_USER_ID = 1L

        const val TAB_WALL = 0
        const val TAB_JOBS = 1
    }
}