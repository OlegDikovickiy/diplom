package ru.netology.nework.ui.users

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentUserDetailsBinding
import ru.netology.nework.ui.posts.PostsAdapter

class UserDetailsFragment : Fragment(R.layout.fragment_user_details) {

    private var _binding: FragmentUserDetailsBinding? = null
    private val binding: FragmentUserDetailsBinding
        get() = _binding ?: error("FragmentUserDetailsBinding is null")

    private lateinit var wallAdapter: PostsAdapter
    private lateinit var jobsAdapter: JobsAdapter

    private var userId: Long = DEFAULT_USER_ID

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentUserDetailsBinding.bind(view)

        userId = requireArguments().getLong(ARG_USER_ID, DEFAULT_USER_ID)

        val user = FakeRepository.getUserById(userId)

        if (user == null) {
            showUserNotFound()
            return
        }

        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.user_appbar_title_format, user.name, user.login)

        binding.name.text = user.name
        binding.login.text = getString(R.string.user_login_format, user.login)

        wallAdapter = PostsAdapter(
            posts = FakeRepository.getPostsByAuthorName(user.name),
            isAuthenticated = AppSession.isAuthenticated,
            onPostClick = { post ->
                findNavController().navigate(
                    R.id.action_userDetailsFragment_to_postDetailsFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onLikeClick = { post ->
                if (AppSession.isAuthenticated) {
                    FakeRepository.likePost(post.id)
                    wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))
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
                FakeRepository.removePost(post.id)
                wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))
                updateEmptyState()
            },
        )

        jobsAdapter = JobsAdapter(
            jobs = FakeRepository.getJobsByUserId(user.id),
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

        showWall()
    }

    private fun showUserNotFound() {
        binding.empty.text = getString(R.string.user_not_found)
        binding.empty.visibility = View.VISIBLE
        binding.header.visibility = View.GONE
        binding.tabs.visibility = View.GONE
        binding.wallList.visibility = View.GONE
        binding.jobsList.visibility = View.GONE
    }

    private fun showWall() {
        val user = FakeRepository.getUserById(userId) ?: return

        binding.wallList.visibility = View.VISIBLE
        binding.jobsList.visibility = View.GONE

        wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))
        updateEmptyState()
    }

    private fun showJobs() {
        binding.wallList.visibility = View.GONE
        binding.jobsList.visibility = View.VISIBLE

        jobsAdapter.submitList(FakeRepository.getJobsByUserId(userId))
        updateEmptyState()
    }

    private fun updateEmptyState() {
        val user = FakeRepository.getUserById(userId) ?: return

        val isWallSelected = binding.wallList.isVisible
        val wallIsEmpty = FakeRepository.getPostsByAuthorName(user.name).isEmpty()
        val jobsAreEmpty = FakeRepository.getJobsByUserId(userId).isEmpty()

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

        val user = FakeRepository.getUserById(userId) ?: return

        wallAdapter.setAuthenticated(AppSession.isAuthenticated)
        wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))

        jobsAdapter.submitList(FakeRepository.getJobsByUserId(userId))

        updateEmptyState()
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