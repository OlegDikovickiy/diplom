package ru.netology.nework.ui.posts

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
import ru.netology.nework.databinding.FragmentPostsBinding

class PostsFragment : Fragment(R.layout.fragment_posts) {

    private var _binding: FragmentPostsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PostsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPostsBinding.bind(view)

        adapter = PostsAdapter(
            posts = FakeRepository.posts,
            isAuthenticated = AppSession.isAuthenticated,
            onPostClick = { post ->
                findNavController().navigate(
                    R.id.action_postsFragment_to_postDetailsFragment,
                    bundleOf("postId" to post.id),
                )
            },
            onLikeClick = { post ->
                if (AppSession.isAuthenticated) {
                    adapter.submitList(FakeRepository.likePost(post.id))
                } else {
                    showAuthRequiredDialog()
                }
            },
            onEditClick = { post ->
                adapter.submitList(FakeRepository.editPost(post.id))
                Toast.makeText(
                    requireContext(),
                    R.string.post_edited_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onRemoveClick = { post ->
                adapter.submitList(FakeRepository.removePost(post.id))
                Toast.makeText(
                    requireContext(),
                    R.string.post_removed_locally,
                    Toast.LENGTH_SHORT,
                ).show()
            },
        )

        binding.postsList.adapter = adapter

        binding.addPost.setOnClickListener {
            if (AppSession.isAuthenticated) {
                adapter.submitList(FakeRepository.addTestPost())
                Toast.makeText(
                    requireContext(),
                    R.string.post_added_locally,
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
        adapter.setAuthenticated(AppSession.isAuthenticated)
        adapter.submitList(FakeRepository.posts)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}