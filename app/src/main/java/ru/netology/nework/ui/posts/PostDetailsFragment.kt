package ru.netology.nework.ui.posts

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentPostDetailsBinding
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Post
import ru.netology.nework.util.DateTimeFormatter
import ru.netology.nework.util.ExternalMediaOpener
import ru.netology.nework.util.MapOpener
import ru.netology.nework.util.SimpleImageLoader
import ru.netology.nework.util.StaticMapTileUrlResolver

class PostDetailsFragment : Fragment(R.layout.fragment_post_details) {

    private var _binding: FragmentPostDetailsBinding? = null
    private val binding: FragmentPostDetailsBinding
        get() = _binding ?: error("FragmentPostDetailsBinding is null")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPostDetailsBinding.bind(view)

        val postId = requireArguments().getLong(ARG_POST_ID)

        loadPost(postId)
    }

    private fun loadPost(postId: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.getPostById(postId)
            }.onSuccess { post ->
                renderPost(post)
            }.onFailure { error ->
                Log.e("PostDetailsFragment", "Post details loading error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.post_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()

                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    private fun renderPost(post: Post) {
        binding.published.text = DateTimeFormatter.format(post.published)
        binding.content.text = post.content

        binding.attachmentImage.isVisible = post.attachment?.type == AttachmentType.IMAGE
        binding.attachmentContainer.isVisible =
            post.attachment?.type == AttachmentType.AUDIO ||
                    post.attachment?.type == AttachmentType.VIDEO

        when (post.attachment?.type) {
            AttachmentType.IMAGE -> {
                SimpleImageLoader.load(
                    imageView = binding.attachmentImage,
                    url = post.attachment.url,
                )

                binding.attachmentImage.setOnClickListener {
                    ExternalMediaOpener.open(requireContext(), post.attachment)
                }
            }

            AttachmentType.VIDEO -> {
                binding.attachmentIcon.setImageResource(R.drawable.ic_video)
                binding.attachment.text = getString(R.string.attachment_video)
            }

            AttachmentType.AUDIO -> {
                binding.attachmentIcon.setImageResource(R.drawable.ic_audio)
                binding.attachment.text = getString(R.string.attachment_audio)
            }

            null -> Unit
        }

        binding.attachmentContainer.setOnClickListener {
            ExternalMediaOpener.open(requireContext(), post.attachment)
        }

        binding.likeCount.text = post.likes.toString()

        val mentionedCount = post.mentionedUsers.size
        binding.mentionedCount.text = mentionedCount.toString()
        binding.mentionedContainer.isVisible = mentionedCount > 0

        binding.mentionedAvatar1.isVisible = mentionedCount >= 1
        binding.mentionedAvatar2.isVisible = mentionedCount >= 2

        binding.mentionedAvatar1.text = post.mentionedUsers
            .getOrNull(0)
            ?.removePrefix("@")
            ?.firstOrNull()
            ?.uppercase()
            ?: ""

        binding.mentionedAvatar2.text = post.mentionedUsers
            .getOrNull(1)
            ?.removePrefix("@")
            ?.firstOrNull()
            ?.uppercase()
            ?: ""

        binding.job.text = getString(
            R.string.author_job_format,
            post.authorJob ?: getString(R.string.looking_for_job),
        )

        binding.mapContainer.isVisible = post.coordinates != null

        post.coordinates?.let { coordinates ->
            binding.mapText.text = getString(
                R.string.location_selected_format,
                coordinates.latitude,
                coordinates.longitude,
            )

            SimpleImageLoader.load(
                imageView = binding.mapImage,
                url = StaticMapTileUrlResolver.resolve(
                    latitude = coordinates.latitude,
                    longitude = coordinates.longitude,
                ),
            )
        }

        binding.mapContainer.setOnClickListener {
            MapOpener.open(requireContext(), post.coordinates)
        }

        binding.likerAvatar1.text = "А"
        binding.likerAvatar2.text = "М"
        binding.likerAvatar3.text = "И"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_POST_ID = "postId"
    }
}