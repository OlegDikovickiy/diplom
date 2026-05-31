package ru.netology.nework

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import kotlinx.coroutines.launch
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private var currentDestinationId: Int? = null
    private var currentShareText: String? = null

    private val topLevelDestinations = setOf(
        R.id.postsFragment,
        R.id.eventsFragment,
        R.id.usersFragment,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBarsInsets()

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment

        navController = navHostFragment.navController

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

            binding.bottomNavigation.doOnLayout {
                updateNavHostBottomMargin()
            }

            when (destination.id) {
                R.id.postDetailsFragment -> {
                    val postId = arguments?.getLong(ARG_POST_ID) ?: 0L
                    loadPostShareText(postId)
                }

                R.id.eventDetailsFragment -> {
                    val eventId = arguments?.getLong(ARG_EVENT_ID) ?: 0L
                    loadEventShareText(eventId)
                }
            }

            invalidateOptionsMenu()
        }

        binding.toolbar.setNavigationOnClickListener {
            navController.navigateUp()
        }
    }

    private fun setupSystemBarsInsets() {
        val appBarInitialPaddingTop = binding.appBarLayout.paddingTop
        val bottomNavigationInitialPaddingBottom = binding.bottomNavigation.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            binding.appBarLayout.updatePadding(
                top = appBarInitialPaddingTop + systemBarsInsets.top,
            )

            binding.bottomNavigation.updatePadding(
                bottom = bottomNavigationInitialPaddingBottom + systemBarsInsets.bottom,
            )

            binding.bottomNavigation.doOnLayout {
                updateNavHostBottomMargin()
            }

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun updateNavHostBottomMargin() {
        binding.navHostFragment.updateLayoutParams<CoordinatorLayout.LayoutParams> {
            bottomMargin = if (binding.bottomNavigation.isVisible) {
                binding.bottomNavigation.height
            } else {
                0
            }
        }
    }

    private fun loadPostShareText(postId: Long) {
        if (postId == 0L) {
            return
        }

        lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.getPostById(postId).content
            }.onSuccess { content ->
                currentShareText = content
                invalidateOptionsMenu()
            }.onFailure { error ->
                Log.e("MainActivity", "Post share content loading error", error)
            }
        }
    }

    private fun loadEventShareText(eventId: Long) {
        if (eventId == 0L) {
            return
        }

        lifecycleScope.launch {
            runCatching {
                NetworkProvider.eventsRepository.getEventById(eventId).content
            }.onSuccess { content ->
                currentShareText = content
                invalidateOptionsMenu()
            }.onFailure { error ->
                Log.e("MainActivity", "Event share content loading error", error)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_appbar, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val isDetailsScreen = currentDestinationId == R.id.postDetailsFragment ||
                currentDestinationId == R.id.eventDetailsFragment

        val isAuthScreen = currentDestinationId == R.id.signInFragment ||
                currentDestinationId == R.id.signUpFragment

        val isMyProfileScreen = currentDestinationId == R.id.myProfileFragment

        val showShare = AppSession.isAuthenticated && isDetailsScreen
        val showAuthItems = !AppSession.isAuthenticated && !isAuthScreen

        menu.findItem(R.id.share)?.isVisible = showShare
        menu.findItem(R.id.profile)?.isVisible = AppSession.isAuthenticated && !isMyProfileScreen
        menu.findItem(R.id.signOut)?.isVisible = AppSession.isAuthenticated
        menu.findItem(R.id.signIn)?.isVisible = showAuthItems
        menu.findItem(R.id.signUp)?.isVisible = showAuthItems

        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.share -> {
                shareCurrentContent()
                true
            }

            R.id.profile -> {
                navController.navigate(R.id.myProfileFragment)
                true
            }

            R.id.signIn -> {
                navController.navigate(R.id.signInFragment)
                true
            }

            R.id.signUp -> {
                navController.navigate(R.id.signUpFragment)
                true
            }

            R.id.signOut -> {
                NetworkProvider.authRepository.signOut()

                Toast.makeText(this, R.string.sign_out, Toast.LENGTH_SHORT).show()

                invalidateOptionsMenu()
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

    private companion object {
        const val ARG_POST_ID = "postId"
        const val ARG_EVENT_ID = "eventId"
    }
}