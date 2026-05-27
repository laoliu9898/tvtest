package com.example

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import coil.load

class MainActivity : ComponentActivity() {

    // Movie data structures
    data class Movie(
        val id: String,
        val title: String,
        val releaseYear: String,
        val origin: String,
        val cast: String,
        val director: String,
        val source: String,
        val description: String,
        val posterUrl: String,
        val bgImageUrl: String,
        val playUrl: String,
        val isSeries: Boolean,
        val totalEpisodes: Int = 1
    )

    private val movies = listOf(
        Movie(
            id = "chachinanfei",
            title = "插翅难飞 (2026)",
            releaseYear = "2027",
            origin = "中国大陆",
            cast = "曲高位, 黄勔, 童飞",
            director = "胡利峰",
            source = "光速资源(切)",
            description = "在九十年代的江北市，刑警雷鸣与新人方晴在缉捕阴狠悍匪姜虎的过程中，陷入生死博弈。绑架、炸弹、卧底与假扮交换人质轮番上演，忠诚与背叛交织。",
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBmXAAJ8EoejOuPQByFG08akhydFkbgtyuOFTiaxcEzsNZbAg0OR9o6-8IqmS6bisR2XKNzlfJebrkAS_R7aBwccYA8Jr5Opnlw7iKJFe3OtQSgoB-i43ePg5-yi0OHpFxMggTINyH_YPGUhJj0dpNPC4TQquaKDQeHA-8iVq6qa0NjUECvvXKhANCmaTegs-anN801el7CeJ0AXmhVRXFTcvGq_2ioISuJFHwN2mgE86pNQ6rp63k1KVncTVp64rdLGC9IlgfaoxGn",
            bgImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCvj_lPg8F1xZs6l_IV5MwegYIZ_GFzRzhcIKNACDrcOP6YZFrQtdE9jwqNMsWyDOoqvRaf-3M1XAk0Pq-sBp_jXnw7ikMr1Ww6mP6fMLQtXgAGOcKoeBu-JFTvySySvvWWZroZ0GHLwHd3PF5oltoFpBZkc5DwMEGfqczgUADX3xdIWCYBsMspP5p77KXfTCCb9zyvEMfrW74-Cc2FURTR5wKCA6voCM3_3jjwqHGnNdE985_UyjTaOR59m70W5LQLts8Dye0OJhxf",
            playUrl = "https://v.gsuus.com/play/e1w6e30a7d8b51",
            isSeries = false,
            totalEpisodes = 1
        ),
        Movie(
            id = "longpojiutian",
            title = "龙破九天",
            releaseYear = "2026",
            origin = "中国",
            cast = "林辰 (配音: 精英组)",
            director = "武侠幻想组",
            source = "精品特源(切)",
            description = "故事发生在一个幻想中的武侠世界，这个世界普通人可以通过不断习武修炼内功，激发自身精神与身体上的潜能。故事主人公林辰，是一个出身平凡，追求习修高强武德与武林至尊境界的行者。面对九天之下各路纷起的强敌，林辰一剑问鼎、名扬九州，拯救苍生危难！",
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBAhrVe7tPnA7AuX2rpjnBhDs-g8maK6DFC8Hih4tPyIjVYKF3ett42osXjSq7rc_fE-tMVA4DnfGJ86Zyt_XiA2tj0GBxa_bJJ4NXfMFSA5yBx6AUgxUSgpz6lFIKzQKMUBjRaXqu9iOik1A5Njb0IFHZtc4AB3mTlOGj4nAXQ9qKMhnXONKWicvu91SoYrVjK32_Dn6QXNgXze03npTe4h6VIOqfdqjdxcNScDgHW2PnYoKv1kPrsX2X8-Te5Q5UcrFvlTQsznlMr",
            bgImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBAhrVe7tPnA7AuX2rpjnBhDs-g8maK6DFC8Hih4tPyIjVYKF3ett42osXjSq7rc_fE-tMVA4DnfGJ86Zyt_XiA2tj0GBxa_bJJ4NXfMFSA5yBx6AUgxUSgpz6lFIKzQKMUBjRaXqu9iOik1A5Njb0IFHZtc4AB3mTlOGj4nAXQ9qKMhnXONKWicvu91SoYrVjK32_Dn6QXNgXze03npTe4h6VIOqfdqjdxcNScDgHW2PnYoKv1kPrsX2X8-Te5Q5UcrFvlTQsznlMr",
            playUrl = "https://v.gsuus.com/play/longpojiutian_e10",
            isSeries = true,
            totalEpisodes = 37
        )
    )

    // State Variables
    private lateinit var prefs: SharedPreferences
    private val favoriteMovieIds = mutableSetOf<String>()
    
    // Series Episodes States
    private val selectedEpisodesMap = mutableMapOf<String, Int>().apply {
        put("longpojiutian", 10) // Episode 10 active by default for longpojiutian
    }
    private var activeEpisodesTab = "1-30" // Tabs inside series picker: either "1-30" or "31-37"
    private var currentlyViewingMovie: Movie? = null

    // Layout Containers
    private lateinit var nsvHomeCatalog: NestedScrollView
    private lateinit var nsvMovieDetails: NestedScrollView
    private lateinit var llSearchView: LinearLayout
    private lateinit var llMyListView: LinearLayout
    private lateinit var nsvProfileView: NestedScrollView

    // Common Toolbar / Navigation references
    private lateinit var tvHeaderTitle: TextView
    private lateinit var btnBack: ImageView
    private lateinit var btnShare: ImageView
    private lateinit var ivAmbientBg: ImageView

    // Tab buttons
    private lateinit var tabHome: LinearLayout
    private lateinit var tabSearch: LinearLayout
    private lateinit var tabMylist: LinearLayout
    private lateinit var tabProfile: LinearLayout

    private lateinit var ivHomeIcon: ImageView
    private lateinit var tvHomeText: TextView
    private lateinit var ivSearchIcon: ImageView
    private lateinit var tvSearchText: TextView
    private lateinit var ivMylistIcon: ImageView
    private lateinit var tvMylistText: TextView
    private lateinit var ivProfileIcon: ImageView
    private lateinit var tvProfileText: TextView

    // Detail Screen references
    private lateinit var ivDetailPoster: ImageView
    private lateinit var tvDetailTitle: TextView
    private lateinit var tvDetailSource: TextView
    private lateinit var tvDetailYear: TextView
    private lateinit var tvDetailOrigin: TextView
    private lateinit var tvDetailCast: TextView
    private lateinit var tvDetailDirector: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var btnActionPlay: com.google.android.material.button.MaterialButton
    private lateinit var btnActionBookmark: com.google.android.material.button.MaterialButton
    private lateinit var tvEpisodeSectionTitle: TextView
    private lateinit var tvEpisodeSectionCount: TextView
    private lateinit var llSeriesTabs: LinearLayout
    private lateinit var btnTabFirst: TextView
    private lateinit var btnTabSecond: TextView
    private lateinit var glEpisodesGrid: GridLayout
    private lateinit var tvDetailLink: TextView
    private lateinit var llDetailTagsContainer: LinearLayout
    private lateinit var tvTagYear: TextView
    private lateinit var tvTagOrigin: TextView
    private lateinit var tvTagCount: TextView

    // Search and Favorites List Elements
    private lateinit var etSearchQuery: EditText
    private lateinit var tvSearchInfo: TextView
    private lateinit var llSearchResultsContainer: LinearLayout
    private lateinit var llFavoritesEmptyState: LinearLayout
    private lateinit var llFavoritesList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("CinematicPrefs", Context.MODE_PRIVATE)
        loadFavoritesFromPrefs()

        initViews()
        registerListeners()

        // Set up first view configurations
        switchToTab("home")
        loadCatalogBanners()
    }

    private fun initViews() {
        // Layout holders
        nsvHomeCatalog = findViewById(R.id.nsv_home_catalog)
        nsvMovieDetails = findViewById(R.id.nsv_movie_details)
        llSearchView = findViewById(R.id.ll_search_view)
        llMyListView = findViewById(R.id.ll_mylist_view)
        nsvProfileView = findViewById(R.id.nsv_profile_view)

        // Toolbar Elements
        tvHeaderTitle = findViewById(R.id.tv_header_title)
        btnBack = findViewById(R.id.btn_back)
        btnShare = findViewById(R.id.btn_share)
        ivAmbientBg = findViewById(R.id.iv_ambient_bg)

        // Bottom Navigation Tabs
        tabHome = findViewById(R.id.tab_home)
        tabSearch = findViewById(R.id.tab_search)
        tabMylist = findViewById(R.id.tab_mylist)
        tabProfile = findViewById(R.id.tab_profile)

        ivHomeIcon = findViewById(R.id.v_tab_home_icon)
        tvHomeText = findViewById(R.id.v_tab_home_text)
        ivSearchIcon = findViewById(R.id.v_tab_search_icon)
        tvSearchText = findViewById(R.id.v_tab_search_text)
        ivMylistIcon = findViewById(R.id.v_tab_mylist_icon)
        tvMylistText = findViewById(R.id.v_tab_mylist_text)
        ivProfileIcon = findViewById(R.id.v_tab_profile_icon)
        tvProfileText = findViewById(R.id.v_tab_profile_text)

        // Detail elements
        ivDetailPoster = findViewById(R.id.iv_detail_poster)
        tvDetailTitle = findViewById(R.id.tv_detail_title)
        tvDetailSource = findViewById(R.id.tv_detail_source)
        tvDetailYear = findViewById(R.id.tv_detail_year)
        tvDetailOrigin = findViewById(R.id.tv_detail_origin)
        tvDetailCast = findViewById(R.id.tv_detail_cast)
        tvDetailDirector = findViewById(R.id.tv_detail_director)
        tvDetailDescription = findViewById(R.id.tv_detail_description)
        btnActionPlay = findViewById(R.id.btn_action_play)
        btnActionBookmark = findViewById(R.id.btn_action_bookmark)
        tvEpisodeSectionTitle = findViewById(R.id.tv_episode_section_title)
        tvEpisodeSectionCount = findViewById(R.id.tv_episode_section_count)
        llSeriesTabs = findViewById(R.id.ll_series_tabs)
        btnTabFirst = findViewById(R.id.btn_tab_first)
        btnTabSecond = findViewById(R.id.btn_tab_second)
        glEpisodesGrid = findViewById(R.id.gl_episodes_grid)
        tvDetailLink = findViewById(R.id.tv_detail_link)
        llDetailTagsContainer = findViewById(R.id.ll_detail_tags_container)
        tvTagYear = findViewById(R.id.tv_tag_year)
        tvTagOrigin = findViewById(R.id.tv_tag_origin)
        tvTagCount = findViewById(R.id.tv_tag_count)

        // Search & Favorites
        etSearchQuery = findViewById(R.id.et_search_query)
        tvSearchInfo = findViewById(R.id.tv_search_info)
        llSearchResultsContainer = findViewById(R.id.ll_search_results_container)
        llFavoritesEmptyState = findViewById(R.id.ll_favorites_empty_state)
        llFavoritesList = findViewById(R.id.ll_favorites_list)
    }

    private fun registerListeners() {
        // Header Controls
        btnBack.setOnClickListener {
            // Drop back to home layout
            currentlyViewingMovie = null
            btnBack.visibility = View.GONE
            tvHeaderTitle.text = "Cinematic Noir"
            switchToTab("home")
        }

        btnShare.setOnClickListener {
            val title = currentlyViewingMovie?.title ?: "Cinematic Noir 影视"
            Toast.makeText(this, "「$title」专属播放链接已成功分享到剪贴板！", Toast.LENGTH_SHORT).show()
        }

        // Bottom Tab items
        tabHome.setOnClickListener { switchToTab("home") }
        tabSearch.setOnClickListener { switchToTab("search") }
        tabMylist.setOnClickListener { switchToTab("mylist") }
        tabProfile.setOnClickListener { switchToTab("profile") }

        // Home card selections
        findViewById<View>(R.id.card_chachinanfei).setOnClickListener {
            openMovieDetail(movies[0])
        }
        findViewById<View>(R.id.card_longpojiutian).setOnClickListener {
            openMovieDetail(movies[1])
        }

        findViewById<View>(R.id.btn_home_play1).setOnClickListener {
            openMovieDetail(movies[0])
            triggerImmediatePlay(movies[0])
        }
        findViewById<View>(R.id.btn_home_play2).setOnClickListener {
            openMovieDetail(movies[1])
        }

        // Detail Action triggers
        btnActionPlay.setOnClickListener {
            currentlyViewingMovie?.let { triggerImmediatePlay(it) }
        }

        btnActionBookmark.setOnClickListener {
            currentlyViewingMovie?.let { toggleFavorite(it) }
        }

        // Pagination Tabs click lists for TV series
        btnTabFirst.setOnClickListener {
            activeEpisodesTab = "1-30"
            btnTabFirst.setBackgroundResource(R.drawable.bg_tab_active)
            btnTabFirst.setTextColor(ContextCompat.getColor(this, R.color.electric_blue_primary))
            btnTabSecond.setBackgroundResource(R.drawable.bg_tab_inactive)
            btnTabSecond.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            renderEpisodesGrid(movies[1])
        }

        btnTabSecond.setOnClickListener {
            activeEpisodesTab = "31-37"
            btnTabSecond.setBackgroundResource(R.drawable.bg_tab_active)
            btnTabSecond.setTextColor(ContextCompat.getColor(this, R.color.electric_blue_primary))
            btnTabFirst.setBackgroundResource(R.drawable.bg_tab_inactive)
            btnTabFirst.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            renderEpisodesGrid(movies[1])
        }

        // Search edit listeners
        etSearchQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                performMoviesSearch(s.toString().trim())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        etSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performMoviesSearch(etSearchQuery.text.toString().trim())
                true
            } else false
        }
    }

    // Swaps visual components of tab systems
    private fun switchToTab(tab: String) {
        // Reset back visual if user switches away from Detail viewing
        if (tab != "details") {
            currentlyViewingMovie = null
            btnBack.visibility = View.GONE
        }

        // Visibility Toggles
        nsvHomeCatalog.visibility = if (tab == "home") View.VISIBLE else View.GONE
        nsvMovieDetails.visibility = if (tab == "details") View.VISIBLE else View.GONE
        llSearchView.visibility = if (tab == "search") View.VISIBLE else View.GONE
        llMyListView.visibility = if (tab == "mylist") View.VISIBLE else View.GONE
        nsvProfileView.visibility = if (tab == "profile") View.VISIBLE else View.GONE

        // Update Header Title depending on chosen tab
        tvHeaderTitle.text = when (tab) {
            "home" -> "Cinematic Noir"
            "details" -> currentlyViewingMovie?.title ?: "影视详情"
            "search" -> "全网检索"
            "mylist" -> "我的收藏夹"
            "profile" -> "用户中心"
            else -> "Cinematic Noir"
        }

        // Active Theme Colors
        val activeColor = ContextCompat.getColor(this, R.color.electric_blue_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)

        ivHomeIcon.imageTintList = ColorStateList.valueOf(if (tab == "home" || (tab == "details" && currentlyViewingMovie != null)) activeColor else inactiveColor)
        tvHomeText.setTextColor(if (tab == "home" || (tab == "details" && currentlyViewingMovie != null)) activeColor else inactiveColor)

        ivSearchIcon.imageTintList = ColorStateList.valueOf(if (tab == "search") activeColor else inactiveColor)
        tvSearchText.setTextColor(if (tab == "search") activeColor else inactiveColor)

        ivMylistIcon.imageTintList = ColorStateList.valueOf(if (tab == "mylist") activeColor else inactiveColor)
        tvMylistText.setTextColor(if (tab == "mylist") activeColor else inactiveColor)

        ivProfileIcon.imageTintList = ColorStateList.valueOf(if (tab == "profile") activeColor else inactiveColor)
        tvProfileText.setTextColor(if (tab == "profile") activeColor else inactiveColor)

        // Set matching ambient backgrounds depending on what is open
        if (tab == "details" && currentlyViewingMovie != null) {
            ivAmbientBg.load(currentlyViewingMovie!!.bgImageUrl)
        } else if (tab == "profile") {
            ivAmbientBg.setImageResource(R.drawable.ic_person)
            ivAmbientBg.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.surface_container))
        } else {
            // Standard ambient fallback (Poster of the first movie)
            ivAmbientBg.load(movies[0].bgImageUrl)
        }

        if (tab == "mylist") {
            renderFavoritesList()
        }
        if (tab == "search") {
            performMoviesSearch(etSearchQuery.text.toString().trim())
        }
    }

    private fun loadCatalogBanners() {
        // Loads catalog cards posters via hotlink!
        findViewById<ImageView>(R.id.iv_catalog_poster_chachinanfei).load(movies[0].posterUrl)
        findViewById<ImageView>(R.id.iv_catalog_poster_longpojiutian).load(movies[1].posterUrl)
    }

    // Opens details page and fills all stats
    private fun openMovieDetail(movie: Movie) {
        currentlyViewingMovie = movie
        switchToTab("details")

        // Enable Back button icon
        btnBack.visibility = View.VISIBLE

        // Binding metadata
        ivDetailPoster.load(movie.posterUrl)
        tvDetailTitle.text = movie.title
        tvDetailSource.text = "来源：" + movie.source
        tvDetailYear.text = "年份：" + movie.releaseYear
        tvDetailOrigin.text = "地区：" + movie.origin
        tvDetailCast.text = "演员：" + movie.cast
        tvDetailDirector.text = "导演：" + movie.director
        tvDetailDescription.text = movie.description
        tvDetailLink.text = "播放地址: " + movie.playUrl

        // Style the active/inactive state of favorites list
        updateBookmarkButtonUI(movie)

        // Render appropriate details indicators for series VS movies
        if (movie.isSeries) {
            // Multi episodes TV Series ("龙破九天")
            llDetailTagsContainer.visibility = View.VISIBLE
            tvTagYear.text = movie.releaseYear
            tvTagOrigin.text = movie.origin
            tvTagCount.text = movie.totalEpisodes.toString() + " 集"

            tvEpisodeSectionTitle.text = "播放列表"
            tvEpisodeSectionCount.text = "共 " + movie.totalEpisodes + " 集"
            llSeriesTabs.visibility = View.VISIBLE

            // Always reset active tab range depending on selection
            val currentEpisode = selectedEpisodesMap[movie.id] ?: 10
            if (currentEpisode <= 30) {
                activeEpisodesTab = "1-30"
                btnTabFirst.setBackgroundResource(R.drawable.bg_tab_active)
                btnTabFirst.setTextColor(ContextCompat.getColor(this, R.color.electric_blue_primary))
                btnTabSecond.setBackgroundResource(R.drawable.bg_tab_inactive)
                btnTabSecond.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            } else {
                activeEpisodesTab = "31-37"
                btnTabSecond.setBackgroundResource(R.drawable.bg_tab_active)
                btnTabSecond.setTextColor(ContextCompat.getColor(this, R.color.electric_blue_primary))
                btnTabFirst.setBackgroundResource(R.drawable.bg_tab_inactive)
                btnTabFirst.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            }

            renderEpisodesGrid(movie)
        } else {
            // Single Film movie ("插翅难飞")
            llDetailTagsContainer.visibility = View.GONE
            tvEpisodeSectionTitle.text = "选集播放"
            tvEpisodeSectionCount.text = "共 1 集"
            llSeriesTabs.visibility = View.GONE

            renderSingleEpisodeButton()
        }
    }

    // Render single square episode button "正片 FEATURE"
    private fun renderSingleEpisodeButton() {
        glEpisodesGrid.removeAllViews()
        glEpisodesGrid.columnCount = 3

        val context = this
        val buttonFrame = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_episode_active)
            layoutParams = GridLayout.LayoutParams().apply {
                width = dpToPx(100)
                height = dpToPx(90)
                setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                currentlyViewingMovie?.let { triggerImmediatePlay(it) }
            }
        }

        val tvMainText = TextView(context).apply {
            text = "正片"
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f)
            setTextColor(ContextCompat.getColor(context, R.color.electric_blue_primary))
            textStyleBold()
            gravity = Gravity.CENTER
        }

        val tvSubText = TextView(context).apply {
            text = "FEATURE"
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 9f)
            setTextColor(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.electric_blue_primary)).withAlpha(153)) // 60% alpha representation
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
            setPadding(0, dpToPx(2), 0, 0)
        }

        buttonFrame.addView(tvMainText)
        buttonFrame.addView(tvSubText)
        glEpisodesGrid.addView(buttonFrame)
    }

    // Dynamic rendering of 37 episodes of TV series inside custom GridLayout container
    private fun renderEpisodesGrid(movie: Movie) {
        glEpisodesGrid.removeAllViews()
        glEpisodesGrid.columnCount = 3

        val startEp = if (activeEpisodesTab == "1-30") 1 else 31
        val endEp = if (activeEpisodesTab == "1-30") Math.min(30, movie.totalEpisodes) else movie.totalEpisodes

        val activeEpisode = selectedEpisodesMap[movie.id] ?: 10

        for (i in startEp..endEp) {
            val isCurrentActive = i == activeEpisode
            val epButton = TextView(this).apply {
                text = "第" + i + "集"
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f)
                gravity = Gravity.CENTER
                setBackgroundResource(if (isCurrentActive) R.drawable.bg_episode_active else R.drawable.bg_episode_inactive)
                setTextColor(ContextCompat.getColor(context, if (isCurrentActive) R.color.electric_blue_primary else R.color.text_secondary))
                if (isCurrentActive) textStyleBold()
                layoutParams = GridLayout.LayoutParams().apply {
                    width = dpToPx(95)
                    height = dpToPx(52)
                    setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
                }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    onEpisodeClicked(movie, i)
                }
            }
            glEpisodesGrid.addView(epButton)
        }
    }

    private fun onEpisodeClicked(movie: Movie, episodeNumber: Int) {
        selectedEpisodesMap[movie.id] = episodeNumber
        
        // Re-render UI highlight elements
        renderEpisodesGrid(movie)

        // Update bottom playlist url dynamically
        val customEpUrl = "https://v.gsuus.com/play/" + movie.id + "_e" + episodeNumber
        tvDetailLink.text = "播放地址: " + customEpUrl

        Toast.makeText(this, "正在为您加载: 第" + episodeNumber + "集...", Toast.LENGTH_SHORT).show()
    }

    private fun triggerImmediatePlay(movie: Movie) {
        val currentEp = if (movie.isSeries) {
            " (第" + (selectedEpisodesMap[movie.id] ?: 10) + "集)"
        } else ""

        Toast.makeText(this, "🎬 立即播放: 「" + movie.title + "」" + currentEp + " 线路加载中...", Toast.LENGTH_LONG).show()
    }

    // SharedPreferences lists toggle save
    private fun toggleFavorite(movie: Movie) {
        if (favoriteMovieIds.contains(movie.id)) {
            favoriteMovieIds.remove(movie.id)
            Toast.makeText(this, "已从收藏夹中移除 「" + movie.title + "」", Toast.LENGTH_SHORT).show()
        } else {
            favoriteMovieIds.add(movie.id)
            Toast.makeText(this, "💖 已成功收藏 「" + movie.title + "」", Toast.LENGTH_SHORT).show()
        }

        saveFavoritesToPrefs()
        updateBookmarkButtonUI(movie)
    }

    private fun updateBookmarkButtonUI(movie: Movie) {
        val isFav = favoriteMovieIds.contains(movie.id)
        if (isFav) {
            btnActionBookmark.text = "已收藏"
            btnActionBookmark.setIconResource(R.drawable.ic_bookmark_filled)
            btnActionBookmark.setIconTintResource(R.color.electric_blue_primary)
            btnActionBookmark.setTextColor(ContextCompat.getColor(this, R.color.electric_blue_primary))
        } else {
            btnActionBookmark.text = "加入收藏"
            btnActionBookmark.setIconResource(R.drawable.ic_bookmark_outline)
            btnActionBookmark.setIconTintResource(R.color.text_primary)
            btnActionBookmark.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        }
    }

    // Favorites page creation
    private fun renderFavoritesList() {
        llFavoritesList.removeAllViews()

        if (favoriteMovieIds.isEmpty()) {
            llFavoritesEmptyState.visibility = View.VISIBLE
            llFavoritesList.visibility = View.GONE
        } else {
            llFavoritesEmptyState.visibility = View.GONE
            llFavoritesList.visibility = View.VISIBLE

            movies.filter { favoriteMovieIds.contains(it.id) }.forEach { movie ->
                val card = layoutInflater.inflate(R.layout.item_custom_catalog_card, llFavoritesList, false)
                
                val ivPoster = card.findViewById<ImageView>(R.id.iv_item_poster)
                val tvTitle = card.findViewById<TextView>(R.id.tv_item_title)
                val tvMeta = card.findViewById<TextView>(R.id.tv_item_meta)
                val btnItemDetail = card.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_item_detail)
                val btnItemDelete = card.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_item_delete)

                ivPoster.load(movie.posterUrl)
                tvTitle.text = movie.title
                tvMeta.text = movie.releaseYear + " / " + movie.origin + " / " + if (movie.isSeries) movie.totalEpisodes.toString() + "集" else "电影"

                btnItemDetail.setOnClickListener {
                    openMovieDetail(movie)
                }

                btnItemDelete.setOnClickListener {
                    toggleFavorite(movie)
                    renderFavoritesList()
                }

                llFavoritesList.addView(card)
            }
        }
    }

    // Real-time Search functionality
    private fun performMoviesSearch(query: String) {
        llSearchResultsContainer.removeAllViews()

        val matches = movies.filter {
            it.title.contains(query, ignoreCase = true) || 
            it.description.contains(query, ignoreCase = true) ||
            it.cast.contains(query, ignoreCase = true) ||
            it.director.contains(query, ignoreCase = true)
        }

        if (matches.isEmpty()) {
            tvSearchInfo.text = "无匹配资源，为您推荐热门内容："
            // Show all recommendation resources
            renderSearchResults(movies)
        } else {
            tvSearchInfo.text = "检索到 " + matches.size + " 个匹配的影视视频："
            renderSearchResults(matches)
        }
    }

    private fun renderSearchResults(results: List<Movie>) {
        results.forEach { movie ->
            val card = layoutInflater.inflate(R.layout.item_custom_catalog_card, llSearchResultsContainer, false)
            
            val ivPoster = card.findViewById<ImageView>(R.id.iv_item_poster)
            val tvTitle = card.findViewById<TextView>(R.id.tv_item_title)
            val tvMeta = card.findViewById<TextView>(R.id.tv_item_meta)
            val btnItemDetail = card.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_item_detail)
            val btnItemDelete = card.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_item_delete)

            ivPoster.load(movie.posterUrl)
            tvTitle.text = movie.title
            tvMeta.text = movie.releaseYear + " / " + movie.origin + " / " + if (movie.isSeries) "电视剧" else "电影"

            btnItemDetail.text = "详情"
            btnItemDelete.text = "播放"
            btnItemDelete.setIconResource(R.drawable.ic_play_arrow)

            btnItemDetail.setOnClickListener {
                openMovieDetail(movie)
            }

            btnItemDelete.setOnClickListener {
                openMovieDetail(movie)
                triggerImmediatePlay(movie)
            }

            llSearchResultsContainer.addView(card)
        }
    }

    // Prefs Serialization Helpers
    private fun saveFavoritesToPrefs() {
        prefs.edit().putStringSet("FavoritesSet", favoriteMovieIds).apply()
    }

    private fun loadFavoritesFromPrefs() {
        favoriteMovieIds.clear()
        val loaded = prefs.getStringSet("FavoritesSet", emptySet())
        if (loaded != null) {
            favoriteMovieIds.addAll(loaded)
        }
    }

    // Helper utilities for visual dimensions conversion inside Kotlin
    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return Math.round(dp.toFloat() * density)
    }

    private fun TextView.textStyleBold() {
        this.setTypeface(this.typeface, android.graphics.Typeface.BOLD)
    }
}

// Dummy Composable to keep screenshot/Compose tests compiling
@androidx.compose.runtime.Composable
fun Greeting(name: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
}

