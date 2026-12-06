package com.firetv.applecinema

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val BG = Color.parseColor("#050505")
    private val GRAY = Color.parseColor("#8E8E93")
    private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    private val priority = listOf("netflix", "youtube", "prime video", "disney")

    private lateinit var prefs: SharedPreferences
    private lateinit var scroll: ScrollView
    private lateinit var content: LinearLayout
    private var featured: Media = Catalog.films[0]
    private var apps: List<AppEntry> = emptyList()
    private var lastFocus: Tag? = null
    private val cache = HashMap<String, Drawable?>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("apple_cinema", MODE_PRIVATE)
        window.setBackgroundDrawable(ColorDrawable(BG))
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
        }
        scroll = ScrollView(this).apply {
            setBackgroundColor(BG)
            isVerticalScrollBarEnabled = false
            clipChildren = false
            clipToPadding = false
            addView(content)
        }
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        apps = loadApps()
        build()
    }

    // Le launcher ne doit pas se fermer avec Retour.
    @Suppress("OVERRIDE_DEPRECATION")
    override fun onBackPressed() {}

    // Touche Menu (≡) de la télécommande : ajouter / retirer des favoris.
    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.keyCode == KeyEvent.KEYCODE_MENU) {
            if (e.action == KeyEvent.ACTION_UP) {
                (currentFocus?.tag as? Tag)?.let { if (it.id.contains(":")) toggleFav(it.id) }
            }
            return true
        }
        return super.dispatchKeyEvent(e)
    }

    // ---------- Construction de l'écran ----------

    private fun build() {
        content.removeAllViews()
        content.addView(hero())
        content.addView(section("Mes applications", apps.map { appCard("apps", it) }))
        content.addView(section("Films", Catalog.films.map { mediaCard("films", it) }))
        content.addView(section("Séries", Catalog.series.map { mediaCard("series", it) }))

        val favs = favs()
        val favViews = apps.filter { "app:" + it.pkg in favs }.map { appCard("fav", it) } +
            (Catalog.films + Catalog.series).filter { "media:" + it.id in favs }.map { mediaCard("fav", it) }
        content.addView(section("Favoris", favViews, "Maintenez OK ou appuyez sur ≡ (Menu) sur un élément pour l'ajouter ici."))
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(40)))

        content.post {
            val target = lastFocus?.let { content.findViewWithTag<View>(it) }
                ?: content.findViewWithTag<View>(Tag("hero", "watch"))
            target?.requestFocus()
        }
    }

    private fun hero(): View {
        val f = FrameLayout(this)
        f.layoutParams = LinearLayout.LayoutParams(MATCH, dp(300))

        val bg = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageDrawable(image(featured, true)
                ?: GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(featured.color, BG)))
        }
        f.addView(bg, FrameLayout.LayoutParams(MATCH, MATCH))

        val left = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.parseColor("#F2050505"), Color.parseColor("#99050505"), Color.TRANSPARENT)
            )
        }
        f.addView(left, FrameLayout.LayoutParams(MATCH, MATCH))

        val bottom = View(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.TRANSPARENT, BG))
        }
        f.addView(bottom, FrameLayout.LayoutParams(MATCH, dp(120), Gravity.BOTTOM))

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM
            setPadding(dp(48), dp(24), dp(48), dp(28))
        }
        col.addView(tv(featured.title, 38f, Color.WHITE, true))
        col.addView(tv(featured.meta, 16f, GRAY, false).apply { setPadding(0, dp(6), 0, 0) })
        col.addView(tv(featured.desc, 17f, Color.parseColor("#D1D1D6"), false).apply {
            maxLines = 3
            setPadding(0, dp(10), 0, dp(18))
            layoutParams = LinearLayout.LayoutParams(dp(520), WRAP)
        })
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(button("▶  Regarder", true, "watch") { watch() })
        buttons.addView(button("Détails", false, "details") { details() })
        col.addView(buttons)
        f.addView(col, FrameLayout.LayoutParams(MATCH, MATCH))
        return f
    }

    private fun section(title: String, items: List<View>, hint: String? = null): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
        }
        box.addView(tv(title, 22f, GRAY, true).apply { setPadding(dp(48), dp(24), dp(48), 0) })
        if (items.isEmpty()) {
            box.addView(tv(hint ?: "", 15f, Color.parseColor("#636366"), false).apply {
                setPadding(dp(48), dp(16), dp(48), dp(24))
            })
            return box
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            clipChildren = false
            clipToPadding = false
        }
        items.forEach { row.addView(it) }
        val hs = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipChildren = false
            clipToPadding = false
            setPadding(dp(48), dp(20), dp(48), dp(20))
            addView(row)
        }
        box.addView(hs)
        return box
    }

    // ---------- Cartes ----------

    private fun mediaCard(section: String, m: Media): View {
        val key = "media:" + m.id
        val card = FrameLayout(this)
        card.layoutParams = LinearLayout.LayoutParams(dp(150), dp(225)).apply { rightMargin = dp(18) }
        val img = image(m, false)
        if (img != null) {
            card.addView(ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageDrawable(img.constantState?.newDrawable() ?: img)
            }, FrameLayout.LayoutParams(MATCH, MATCH))
        } else {
            card.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(m.color, Color.parseColor("#0B0B0C")))
            card.addView(tv(m.title, 17f, Color.WHITE, true).apply {
                gravity = Gravity.BOTTOM
                setPadding(dp(14), dp(14), dp(14), dp(16))
            }, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        decorate(card, key, 14)
        val ring = addRing(card, 14)
        makeFocusable(card, Tag(section, key), ring, 1.1f)
        card.setOnClickListener {
            featured = m
            lastFocus = Tag("hero", "watch")
            build()
        }
        card.setOnLongClickListener { toggleFav(key); true }
        return card
    }

    private fun appCard(section: String, a: AppEntry): View {
        val key = "app:" + a.pkg
        val card = FrameLayout(this)
        card.layoutParams = LinearLayout.LayoutParams(dp(220), dp(124)).apply { rightMargin = dp(18) }
        card.background = GradientDrawable().apply {
            setColor(Color.parseColor("#1C1C1E"))
            cornerRadius = dp(16).toFloat()
        }
        val d = a.icon.constantState?.newDrawable() ?: a.icon
        if (a.isBanner) {
            card.addView(ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageDrawable(d)
            }, FrameLayout.LayoutParams(MATCH, MATCH))
        } else {
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
            }
            box.addView(ImageView(this).apply { setImageDrawable(d) }, LinearLayout.LayoutParams(dp(56), dp(56)))
            box.addView(tv(a.label, 14f, Color.WHITE, false).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(dp(8), dp(8), dp(8), 0)
            })
            card.addView(box, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        decorate(card, key, 16)
        val ring = addRing(card, 16)
        makeFocusable(card, Tag(section, key), ring, 1.08f)
        card.setOnClickListener { launch(a.pkg) }
        card.setOnLongClickListener { toggleFav(key); true }
        return card
    }

    private fun decorate(card: FrameLayout, key: String, radius: Int) {
        card.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, dp(radius).toFloat())
            }
        }
        card.clipToOutline = true
        if (key in favs()) {
            card.addView(tv("★", 16f, Color.parseColor("#FFD60A"), true).apply {
                setPadding(0, dp(8), dp(10), 0)
            }, FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP or Gravity.END))
        }
    }

    private fun addRing(card: FrameLayout, radius: Int): View {
        val ring = View(this).apply {
            background = GradientDrawable().apply {
                setStroke(dp(3), Color.WHITE)
                cornerRadius = dp(radius).toFloat()
                setColor(Color.TRANSPARENT)
            }
            alpha = 0f
        }
        card.addView(ring, FrameLayout.LayoutParams(MATCH, MATCH))
        return ring
    }

    private fun button(txt: String, primary: Boolean, id: String, action: () -> Unit): View {
        val t = tv(txt, 16f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(30), dp(13), dp(30), dp(13))
            layoutParams = LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dp(14) }
        }
        fun paint(focused: Boolean) {
            val c = when {
                focused -> Color.WHITE
                primary -> Color.parseColor("#3A3A3C")
                else -> Color.parseColor("#33FFFFFF")
            }
            t.background = GradientDrawable().apply { setColor(c); cornerRadius = dp(12).toFloat() }
            t.setTextColor(if (focused) Color.BLACK else Color.WHITE)
        }
        paint(false)
        makeFocusable(t, Tag("hero", id), null, 1.06f) { paint(it) }
        t.setOnClickListener { action() }
        return t
    }

    private fun makeFocusable(v: View, tag: Tag, ring: View?, scale: Float, onChange: ((Boolean) -> Unit)? = null) {
        v.tag = tag
        v.isFocusable = true
        v.isClickable = true
        v.setOnFocusChangeListener { view, has ->
            if (has) lastFocus = tag
            val s = if (has) scale else 1f
            view.animate().scaleX(s).scaleY(s).setDuration(160).start()
            ring?.animate()?.alpha(if (has) 1f else 0f)?.setDuration(160)?.start()
            onChange?.invoke(has)
        }
    }

    // ---------- Actions ----------

    private fun launch(pkg: String) {
        val i = packageManager.getLeanbackLaunchIntentForPackage(pkg)
            ?: packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) startActivity(i) else toast("Application introuvable")
    }

    private fun watch() {
        val a = apps.firstOrNull { rank(it.label) >= 0 }
        if (a != null) launch(a.pkg) else toast("Aucune application de streaming détectée")
    }

    private fun details() {
        AlertDialog.Builder(this)
            .setTitle(featured.title)
            .setMessage(featured.meta + "\n\n" + featured.desc)
            .setPositiveButton("Fermer", null)
            .show()
    }

    private fun favs(): Set<String> = prefs.getStringSet("favs", emptySet()) ?: emptySet()

    private fun toggleFav(key: String) {
        val s = favs().toMutableSet()
        if (!s.add(key)) s.remove(key)
        prefs.edit().putStringSet("favs", s).apply()
        build()
    }

    // ---------- Données ----------

    private fun rank(label: String): Int {
        val l = label.lowercase()
        return priority.indexOfFirst { l.contains(it) }
    }

    private fun loadApps(): List<AppEntry> {
        val pm = packageManager
        val seen = LinkedHashMap<String, AppEntry>()
        for (cat in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val q = Intent(Intent.ACTION_MAIN).addCategory(cat)
            for (ri in pm.queryIntentActivities(q, 0)) {
                val pkg = ri.activityInfo.packageName
                if (pkg == packageName || seen.containsKey(pkg)) continue
                val banner = ri.activityInfo.loadBanner(pm) ?: ri.activityInfo.applicationInfo.loadBanner(pm)
                seen[pkg] = AppEntry(pkg, ri.loadLabel(pm).toString(), banner ?: ri.loadIcon(pm), banner != null)
            }
        }
        return seen.values.sortedWith(
            compareBy({ val r = rank(it.label); if (r < 0) 99 else r }, { it.label.lowercase() })
        )
    }

    private fun image(m: Media, wide: Boolean): Drawable? {
        val names = if (wide) listOf("backdrop_" + m.id, "poster_" + m.id) else listOf("poster_" + m.id)
        for (n in names) {
            if (cache.containsKey(n)) {
                val c = cache[n]
                if (c != null) return c
                continue
            }
            val id = resources.getIdentifier(n, "drawable", packageName)
            val d: Drawable? = if (id == 0) null else {
                val o = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.RGB_565   // moitié moins de RAM
                    inSampleSize = 2
                }
                BitmapDrawable(resources, BitmapFactory.decodeResource(resources, id, o))
            }
            cache[n] = d
            if (d != null) return d
        }
        return null
    }

    // ---------- Utilitaires ----------

    private fun tv(s: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        typeface = Typeface.create(if (bold) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
