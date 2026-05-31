package ru.netology.nework.ui.users

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayout
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentMyProfileBinding
import ru.netology.nework.ui.posts.PostsAdapter

class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {

    private var _binding: FragmentMyProfileBinding? = null
    private val binding: FragmentMyProfileBinding
        get() = _binding ?: error("FragmentMyProfileBinding is null")

    private lateinit var wallAdapter: PostsAdapter
    private lateinit var jobsAdapter: JobsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentMyProfileBinding.bind(view)

        val user = FakeRepository.getCurrentUser()

        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.my_profile)

        binding.name.text = user.name
        binding.login.text = getString(R.string.user_login_format, user.login)

        wallAdapter = PostsAdapter(
            posts = FakeRepository.getPostsByAuthorName(user.name),
            isAuthenticated = AppSession.isAuthenticated,
            onPostClick = { post ->
                findNavController().navigate(
                    R.id.action_myProfileFragment_to_postDetailsFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onLikeClick = { post ->
                FakeRepository.likePost(post.id)
                wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))
            },
            onEditClick = { post ->
                findNavController().navigate(
                    R.id.action_myProfileFragment_to_postEditFragment,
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

        showWall()
    }

    private fun confirmRemoveJob(jobId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.remove)
            .setMessage(R.string.remove_job_confirmation)
            .setPositiveButton(R.string.remove) { _, _ ->
                FakeRepository.removeJob(jobId)
                jobsAdapter.submitList(FakeRepository.getJobsByUserId(FakeRepository.getCurrentUser().id))
                updateEmptyState()

                Toast.makeText(
                    requireContext(),
                    R.string.job_removed_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showWall() {
        val user = FakeRepository.getCurrentUser()

        binding.wallList.visibility = View.VISIBLE
        binding.jobsList.visibility = View.GONE
        binding.addJob.visibility = View.GONE

        wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))
        updateEmptyState()
    }

    private fun showJobs() {
        val user = FakeRepository.getCurrentUser()

        binding.wallList.visibility = View.GONE
        binding.jobsList.visibility = View.VISIBLE
        binding.addJob.visibility = View.VISIBLE

        jobsAdapter.submitList(FakeRepository.getJobsByUserId(user.id))
        updateEmptyState()
    }

    private fun updateEmptyState() {
        val user = FakeRepository.getCurrentUser()

        val isWallSelected = binding.wallList.isVisible
        val wallIsEmpty = FakeRepository.getPostsByAuthorName(user.name).isEmpty()
        val jobsAreEmpty = FakeRepository.getJobsByUserId(user.id).isEmpty()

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

        val user = FakeRepository.getCurrentUser()

        wallAdapter.submitList(FakeRepository.getPostsByAuthorName(user.name))
        jobsAdapter.submitList(FakeRepository.getJobsByUserId(user.id))

        updateEmptyState()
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