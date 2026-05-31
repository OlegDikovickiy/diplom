package ru.netology.nework.ui.posts

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.R
import ru.netology.nework.databinding.ItemPostBinding
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Post
import ru.netology.nework.util.DateTimeFormatter
import ru.netology.nework.util.ExternalMediaOpener
import ru.netology.nework.util.SimpleImageLoader

class PostsAdapter(
    private var posts: List<Post>,
    private var isAuthenticated: Boolean,
    private val onPostClick: (Post) -> Unit,
    private val onLikeClick: (Post) -> Unit,
    private val onEditClick: (Post) -> Unit,
    private val onRemoveClick: (Post) -> Unit,
) : RecyclerView.Adapter<PostsAdapter.PostViewHolder>() {

    fun submitList(newPosts: List<Post>) {
        posts = newPosts
        notifyDataSetChanged()
    }

    fun setAuthenticated(value: Boolean) {
        isAuthenticated = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )

        return PostViewHolder(
            binding = binding,
            isAuthenticatedProvider = { isAuthenticated },
            onPostClick = onPostClick,
            onLikeClick = onLikeClick,
            onEditClick = onEditClick,
            onRemoveClick = onRemoveClick,
        )
    }

    override fun getItemCount(): Int = posts.size

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    class PostViewHolder(
        private val binding: ItemPostBinding,
        private val isAuthenticatedProvider: () -> Boolean,
        private val onPostClick: (Post) -> Unit,
        private val onLikeClick: (Post) -> Unit,
        private val onEditClick: (Post) -> Unit,
        private val onRemoveClick: (Post) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.avatar.text = post.author.firstOrNull()?.uppercase() ?: "?"
            binding.author.text = post.author
            binding.published.text = DateTimeFormatter.format(post.published)
            binding.content.text = post.content

            binding.likeIcon.setImageResource(
                if (post.likedByMe) R.drawable.ic_like_filled else R.drawable.ic_like,
            )
            binding.likeCount.text = post.likes.toString()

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
                        ExternalMediaOpener.open(itemView.context, post.attachment)
                    }
                }

                AttachmentType.VIDEO -> {
                    binding.attachmentIcon.setImageResource(R.drawable.ic_video)
                    binding.attachment.text = itemView.context.getString(R.string.attachment_video)
                }

                AttachmentType.AUDIO -> {
                    binding.attachmentIcon.setImageResource(R.drawable.ic_audio)
                    binding.attachment.text = itemView.context.getString(R.string.attachment_audio)
                }

                null -> Unit
            }

            binding.attachmentContainer.setOnClickListener {
                ExternalMediaOpener.open(itemView.context, post.attachment)
            }

            binding.linkContainer.isVisible = post.link != null
            binding.link.text = post.link.orEmpty()
            binding.linkContainer.setOnClickListener {
                val url = post.link ?: return@setOnClickListener
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                itemView.context.startActivity(intent)
            }

            binding.menu.isVisible = post.ownedByMe && isAuthenticatedProvider()
            binding.menu.setOnClickListener {
                PopupMenu(itemView.context, binding.menu).apply {
                    inflate(R.menu.menu_card_owner)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.edit -> {
                                onEditClick(post)
                                true
                            }

                            R.id.remove -> {
                                onRemoveClick(post)
                                true
                            }

                            else -> false
                        }
                    }
                }.show()
            }

            binding.likeButton.setOnClickListener {
                onLikeClick(post)
            }

            binding.shareButton.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, post.content)
                }

                itemView.context.startActivity(
                    Intent.createChooser(
                        intent,
                        itemView.context.getString(R.string.share),
                    ),
                )
            }

            binding.card.setOnClickListener {
                onPostClick(post)
            }
        }
    }
}