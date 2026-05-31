package ru.netology.nework.ui.users

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentMyProfileBinding
import ru.netology.nework.model.Job
import ru.netology.nework.model.Post
import ru.netology.nework.model.User
import ru.netology.nework.ui.posts.PostsAdapter

class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {

    private var _binding: FragmentMyProfileBinding? = null
    private val binding: FragmentMyProfileBinding
        get() = _binding ?: error("FragmentMyProfileBinding is null")

    private lateinit var wallAdapter: PostsAdapter
    private lateinit var jobsAdapter: JobsAdapter

    private var currentUser: User? = null
    private var currentPosts: List<Post> = emptyList()
    private var currentJobs: List<Job> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentMyProfileBinding.bind(view)

        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.my_profile)

        wallAdapter = PostsAdapter(
            posts = emptyList(),
            isAuthenticated = AppSession.isAuthenticated,
            onPostClick = { post ->
                findNavController().navigate(
                    R.id.action_myProfileFragment_to_postDetailsFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onLikeClick = { post ->
                likePost(post)
            },
            onEditClick = { post ->
                findNavController().navigate(
                    R.id.action_myProfileFragment_to_postEditFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onRemoveClick = { post ->
                removePost(post)
            },
        )

        jobsAdapter = JobsAdapter(
            jobs = emptyList(),
            onEditClick = { job ->
                findNavController().navigate(
                    R.id.action_myProfileFragment_to_jobEditFragment,
                    bundleOf("jobId" to job.id),
                )
            },
            onRemoveClick = { job ->
                confirmRemoveJob(job.id)
            },
        )

        binding.wallList.adapter = wallAdapter
        binding.jobsList.adapter = jobsAdapter

        binding.addJob.setOnClickListener {
            findNavController().navigate(
                R.id.action_myProfileFragment_to_jobEditFragment,
                bundleOf("jobId" to 0L),
            )
        }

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

        loadProfile()
    }

    private fun loadProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                val user = NetworkProvider.usersRepository.getUserById(AppSession.userId)
                    ?: error("Current user not found")

                val myPosts = NetworkProvider.postsRepository.getPosts()
                    .filter { post ->
                        post.ownedByMe || post.author == user.name
                    }

                val myJobs = NetworkProvider.jobsRepository.getMyJobs()

                Triple(user, myPosts, myJobs)
            }.onSuccess { result ->
                val user = result.first
                val posts = result.second
                val jobs = result.third

                currentUser = user
                currentPosts = posts
                currentJobs = jobs

                renderUser(user)

                if (binding.jobsList.isVisible) {
                    showJobs()
                } else {
                    showWall()
                }
            }.onFailure { error ->
                Log.e("MyProfileFragment", "Profile loading error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.profile_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun renderUser(user: User) {
        binding.name.text = user.name
        binding.login.text = getString(R.string.user_login_format, user.login)

        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.user_appbar_title_format, user.name, user.login)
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
                Log.e("MyProfileFragment", "Post like error", error)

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
                Log.e("MyProfileFragment", "Post remove error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.remove_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun confirmRemoveJob(jobId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.remove)
            .setMessage(R.string.remove_job_confirmation)
            .setPositiveButton(R.string.remove) { _, _ ->
                removeJob(jobId)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun removeJob(jobId: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.jobsRepository.removeJob(jobId)
            }.onSuccess { jobs ->
                currentJobs = jobs

                jobsAdapter.submitList(currentJobs)
                updateEmptyState()

                Toast.makeText(
                    requireContext(),
                    R.string.job_removed,
                    Toast.LENGTH_SHORT,
                ).show()
            }.onFailure { error ->
                Log.e("MyProfileFragment", "Job remove error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.job_remove_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun showWall() {
        binding.wallList.visibility = View.VISIBLE
        binding.jobsList.visibility = View.GONE
        binding.addJob.visibility = View.GONE

        wallAdapter.submitList(currentPosts)
        updateEmptyState()
    }

    private fun showJobs() {
        binding.wallList.visibility = View.GONE
        binding.jobsList.visibility = View.VISIBLE
        binding.addJob.visibility = View.VISIBLE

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

        loadProfile()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val TAB_WALL = 0
        const val TAB_JOBS = 1
    }
}