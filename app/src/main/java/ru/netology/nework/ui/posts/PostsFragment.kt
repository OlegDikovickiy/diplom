package ru.netology.nework.ui.posts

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
import ru.netology.nework.databinding.FragmentPostsBinding
import ru.netology.nework.model.Post

class PostsFragment : Fragment(R.layout.fragment_posts) {

    private var _binding: FragmentPostsBinding? = null
    private val binding: FragmentPostsBinding
        get() = _binding ?: error("FragmentPostsBinding is null")

    private lateinit var adapter: PostsAdapter
    private var currentPosts: List<Post> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPostsBinding.bind(view)

        adapter = PostsAdapter(
            posts = emptyList(),
            isAuthenticated = AppSession.isAuthenticated,
            onPostClick = { post ->
                findNavController().navigate(
                    R.id.action_postsFragment_to_postDetailsFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onLikeClick = { post ->
                if (AppSession.isAuthenticated) {
                    likePost(post)
                } else {
                    showAuthRequiredDialog()
                }
            },
            onEditClick = { post ->
                findNavController().navigate(
                    R.id.action_postsFragment_to_postEditFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onRemoveClick = { post ->
                if (AppSession.isAuthenticated) {
                    removePost(post)
                } else {
                    showAuthRequiredDialog()
                }
            },
        )

        binding.postsList.adapter = adapter

        binding.addPost.setOnClickListener {
            if (AppSession.isAuthenticated) {
                findNavController().navigate(
                    R.id.action_postsFragment_to_postEditFragment,
                    bundleOf("postId" to 0L),
                )
            } else {
                showAuthRequiredDialog()
            }
        }

        loadPosts()
    }

    private fun loadPosts() {
        binding.progress.isVisible = true
        binding.error.isVisible = false

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.getPosts()
            }.onSuccess { posts ->
                currentPosts = posts
                showPosts(posts)
            }.onFailure { error ->
                Log.e("PostsFragment", "Posts loading error", error)

                currentPosts = emptyList()
                showPosts(emptyList())

                binding.error.isVisible = true
            }
        }
    }

    private fun likePost(post: Post) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.likePost(post)
            }.onSuccess { updatedPost ->
                currentPosts = currentPosts.map { currentPost ->
                    if (currentPost.id == updatedPost.id) updatedPost else currentPost
                }

                showPosts(currentPosts)
            }.onFailure { error ->
                Log.e("PostsFragment", "Post like error", error)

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

    private fun removePost(post: Post) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.removePost(post.id)
            }.onSuccess { posts ->
                currentPosts = posts
                showPosts(posts)

                Toast.makeText(
                    requireContext(),
                    R.string.post_removed_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            }.onFailure { error ->
                Log.e("PostsFragment", "Post remove error", error)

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

    private fun showPosts(posts: List<Post>) {
        binding.progress.isVisible = false
        adapter.submitList(posts)
    }

    private fun showAuthRequiredDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.auth_required_title)
            .setMessage(R.string.auth_required_post_message)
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

        if (currentPosts.isNotEmpty()) {
            adapter.submitList(currentPosts)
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