package ru.netology.nework

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentDestinationId: Int? = null
    private var currentShareText: String? = null

    private val topLevelDestinations = setOf(
        R.id.postsFragment,
        R.id.eventsFragment,
        R.id.usersFragment,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment

        val navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, arguments ->
            currentDestinationId = destination.id
            currentShareText = null

            supportActionBar?.title = destination.label

            val isTopLevelDestination = destination.id in topLevelDestinations

            supportActionBar?.setDisplayHomeAsUpEnabled(!isTopLevelDestination)

            binding.bottomNavigation.visibility = if (isTopLevelDestination) {
                View.VISIBLE
            } else {
                View.GONE
            }

            when (destination.id) {
                R.id.postDetailsFragment -> {
                    val postId = arguments?.getLong("postId") ?: 0L
                    currentShareText = FakeRepository.getPostById(postId)?.content
                }

                R.id.eventDetailsFragment -> {
                    val eventId = arguments?.getLong("eventId") ?: 0L
                    currentShareText = FakeRepository.getEventById(eventId)?.content
                }
            }

            invalidateOptionsMenu()
        }

        binding.toolbar.setNavigationOnClickListener {
            navController.navigateUp()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_appbar, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val isDetailsScreen = currentDestinationId == R.id.postDetailsFragment ||
                currentDestinationId == R.id.eventDetailsFragment

        val showShare = AppSession.isAuthenticated && isDetailsScreen

        menu.findItem(R.id.share)?.isVisible = showShare
        menu.findItem(R.id.signIn)?.isVisible = !AppSession.isAuthenticated
        menu.findItem(R.id.signUp)?.isVisible = !AppSession.isAuthenticated

        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.share -> {
                shareCurrentContent()
                true
            }

            R.id.signIn -> {
                Toast.makeText(this, R.string.sign_in_stub, Toast.LENGTH_SHORT).show()
                true
            }

            R.id.signUp -> {
                Toast.makeText(this, R.string.sign_up_stub, Toast.LENGTH_SHORT).show()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun shareCurrentContent() {
        val text = currentShareText

        if (text.isNullOrBlank()) {
            Toast.makeText(this, R.string.share_content_empty, Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }

        startActivity(
            Intent.createChooser(
                intent,
                getString(R.string.share),
            ),
        )
    }
}