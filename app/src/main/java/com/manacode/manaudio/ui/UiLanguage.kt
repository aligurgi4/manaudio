package com.manacode.manaudio.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object UiLanguage {
    var current by mutableStateOf("en")
}

private val countPattern = Regex("^(\\d+) (songs|tracks|albums|results|playlists|items|found)$")
private val minutePattern = Regex("^(\\d+) min$")
private val hourMinutePattern = Regex("^(\\d+) hr (\\d+) min$")
private val hourPattern = Regex("^(\\d+) hr$")
private val minuteAgoPattern = Regex("^(\\d+)m ago$")
private val hourAgoPattern = Regex("^(\\d+)h ago$")
private val dayAgoPattern = Regex("^(\\d+)d ago$")
private val weekAgoPattern = Regex("^(\\d+)w ago$")
private val pluralPatterns = listOf(
    Regex("(\\d+) songs") to "آهنگ",
    Regex("(\\d+) tracks") to "قطعه",
    Regex("(\\d+) albums") to "آلبوم",
    Regex("(\\d+) artists") to "هنرمند",
    Regex("(\\d+) playlists") to "فهرست پخش",
)

fun tr(value: String): String {
    if (UiLanguage.current != "fa") return value
    persian[value]?.let { return it }
    val count = countPattern.matchEntire(value)
    if (count != null) {
        val number = count.groupValues[1].toPersianDigits()
        val noun = when (count.groupValues[2]) {
            "songs" -> "آهنگ"
            "tracks" -> "قطعه"
            "albums" -> "آلبوم"
            "results" -> "نتیجه"
            "playlists" -> "فهرست پخش"
            "items" -> "مورد"
            else -> "پیدا شد"
        }
        return "$number $noun"
    }
    minutePattern.matchEntire(value)?.let { return "${it.groupValues[1].toPersianDigits()} دقیقه" }
    hourMinutePattern.matchEntire(value)?.let {
        return "${it.groupValues[1].toPersianDigits()} ساعت و ${it.groupValues[2].toPersianDigits()} دقیقه"
    }
    hourPattern.matchEntire(value)?.let { return "${it.groupValues[1].toPersianDigits()} ساعت" }
    minuteAgoPattern.matchEntire(value)?.let { return "${it.groupValues[1].toPersianDigits()} دقیقه پیش" }
    hourAgoPattern.matchEntire(value)?.let { return "${it.groupValues[1].toPersianDigits()} ساعت پیش" }
    dayAgoPattern.matchEntire(value)?.let { return "${it.groupValues[1].toPersianDigits()} روز پیش" }
    weekAgoPattern.matchEntire(value)?.let { return "${it.groupValues[1].toPersianDigits()} هفته پیش" }
    var localized = value
    pluralPatterns.forEach { (pattern, noun) ->
        localized = pattern.replace(localized) { "${it.groupValues[1].toPersianDigits()} $noun" }
    }
    when {
        value.startsWith("Added to ") -> return "به «${value.removePrefix("Added to ")}" + "» اضافه شد"
        value.startsWith("Already in ") -> return "از قبل در «${value.removePrefix("Already in ")}" + "» است"
        value.startsWith("Remove from ") -> return "حذف از ${value.removePrefix("Remove from ")}"
        value.startsWith("Album · ") -> return "آلبوم · ${value.removePrefix("Album · ")}"
        value.startsWith("Artist · ") -> return "هنرمند · ${value.removePrefix("Artist · ")}"
        value.startsWith("Folder · ") -> return "پوشه · ${value.removePrefix("Folder · ")}"
        value.startsWith("Hide clips shorter than ") -> return "پنهان‌کردن قطعه‌های کوتاه‌تر از ${value.substringAfterLast(' ').removeSuffix("s").toPersianDigits()} ثانیه"
        value.startsWith("Scanning · ") -> return "در حال اسکن · ${value.removePrefix("Scanning · ").replace(" found", " مورد پیدا شد").toPersianDigits()}"
        value.startsWith("Pausing in ") -> return "توقف پس از ${value.removePrefix("Pausing in ")}"
        value.startsWith("Sleep timer set for ") -> return "تایمر خواب برای ${value.removePrefix("Sleep timer set for ").replace(" min", " دقیقه").toPersianDigits()} تنظیم شد"
        value.startsWith("Indexed in ") -> return "نمایه‌سازی در ${tr(value.removePrefix("Indexed in ").substringBefore(" · "))} · ${tr(value.substringAfter(" · ", ""))}".trimEnd(' ', '·')
        value.startsWith("Indexed ") -> return "نمایه‌سازی‌شده ${tr(value.removePrefix("Indexed "))}"
        value.startsWith("Nothing in the library matches “") && value.endsWith("”. Try a shorter phrase or a different spelling.") -> {
            val query = value.removePrefix("Nothing in the library matches “").substringBefore("”. Try a shorter phrase")
            return "در کتابخانه موردی برای «$query» پیدا نشد. عبارت کوتاه‌تر یا املای دیگری را امتحان کنید."
        }
        value.startsWith("On · ") -> return "روشن · ${tr(value.removePrefix("On · "))}"
        value.startsWith("Off · ") -> return "خاموش · ${tr(value.removePrefix("Off · "))}"
        value.startsWith("The ") && value.endsWith(" you selected will be added.") -> {
            val countText = value.removePrefix("The ").substringBefore(" you selected")
            return "$countText انتخاب‌شده اضافه می‌شود."
        }
        value.startsWith("“") && value.endsWith("” will be removed. The songs themselves stay in your library.") -> {
            val name = value.substringAfter('“').substringBefore('”')
            return "فهرست «$name» حذف می‌شود؛ خود آهنگ‌ها در کتابخانه باقی می‌مانند."
        }
    }
    return localized
}

private fun String.toPersianDigits(): String = map { char ->
    if (char in '0'..'9') ('۰'.code + (char.code - '0'.code)).toChar() else char
}.joinToString("")

private val persian = mapOf(
    "Home" to "خانه", "Library" to "کتابخانه", "Playlists" to "فهرست پخش", "Settings" to "تنظیمات",
    "Search" to "جست‌وجو", "YOUR LIBRARY" to "کتابخانهٔ شما", "Shuffle all" to "پخش تصادفی همه",
    "Favorites" to "علاقه‌مندی‌ها", "See all" to "مشاهدهٔ همه", "Picked up" to "ادامهٔ شنیدن",
    "New in your library" to "تازه در کتابخانه", "Recently added" to "تازه‌اضافه‌شده‌ها",
    "Albums" to "آلبوم‌ها", "Artists" to "هنرمندان", "Folders" to "پوشه‌ها", "Songs" to "آهنگ‌ها",
    "Songs, albums, artists, folders" to "آهنگ، آلبوم، هنرمند و پوشه", "Search songs, albums, artists" to "جست‌وجوی آهنگ، آلبوم و هنرمند",
    "Search the local library" to "جست‌وجو در کتابخانهٔ محلی", "No matches" to "موردی پیدا نشد",
    "Settings" to "تنظیمات", "Appearance" to "نمایش", "APPEARANCE" to "نمایش", "LIBRARY" to "کتابخانه",
    "PLAYBACK" to "پخش", "NOTIFICATION" to "اعلان", "ABOUT" to "درباره", "VISUALIZER" to "نمایشگر صدا",
    "Mini cava" to "کاوای کوچک", "Small bars beside the mini player" to "میله‌های کوچک کنار پخش‌کنندهٔ جمع‌وجور",
    "Reduce motion" to "کاهش حرکت", "Calmer transitions and visualizer" to "حرکت و نمایشگر صدای آرام‌تر",
    "Scan on launch" to "اسکن هنگام بازشدن", "Refresh the index when Manaudio opens" to "با بازشدن مان‌آدیو، کتابخانه تازه‌سازی شود",
    "Minimum length" to "حداقل مدت", "Scan now" to "اسکن اکنون",
    "Clear artwork cache" to "پاک‌کردن حافظهٔ تصویرها", "Frees decoded covers. The library index stays." to "تصویرهای ذخیره‌شده پاک می‌شوند؛ نمایهٔ کتابخانه باقی می‌ماند.",
    "Resume last session" to "ادامه از جلسهٔ قبل", "Return to the last track and position" to "بازگشت به آهنگ و زمان قبلی",
    "Skip silence" to "ردکردن سکوت", "Jump over silent passages" to "عبور از بخش‌های بی‌صدا",
    "Playback speed" to "سرعت پخش", "Equalizer" to "اکولایزر", "Sleep timer" to "تایمر خواب",
    "Pause playback after a set time" to "توقف پخش پس از مدت مشخص", "Pause playback after a set time." to "توقف پخش پس از مدت مشخص.",
    "PLAYBACK NOTIFICATION" to "اعلان پخش", "Tap to choose how Manaudio notifications appear on the lock screen and shade." to "برای انتخاب نحوهٔ نمایش اعلان‌های مان‌آدیو در صفحهٔ قفل و نوار اعلان بزنید.",
    "Manaudio 1.0.0 · local only" to "مان‌آدیو ۱٫۰٫۰ · فقط محلی", "Manaudio reads audio with MediaStore, keeps the index on this device, and never sends listening data anywhere. No network permission is requested." to "مان‌آدیو موسیقی را با MediaStore می‌خواند، نمایه را روی همین دستگاه نگه می‌دارد و هیچ دادهٔ شنیداری‌ای ارسال نمی‌کند. دسترسی شبکه هم نمی‌خواهد.",
    "The library is quiet." to "کتابخانه هنوز خالی است.", "Allow music access" to "اجازهٔ دسترسی به موسیقی",
    "Access was not granted. Enable music access in system settings to continue." to "دسترسی داده نشد. برای ادامه، دسترسی موسیقی را در تنظیمات دستگاه فعال کنید.",
    "Browse library" to "مرور کتابخانه", "Scan library" to "اسکن کتابخانه", "Scan again" to "اسکن دوباره",
    "Scanning library" to "در حال اسکن کتابخانه", "INDEXING LIBRARY" to "نمایه‌سازی کتابخانه",
    "Copy audio files to this device, let Android index them, then scan again. Manaudio looks in Music, Downloads, and every shared folder." to "فایل‌های صوتی را به دستگاه کپی کنید، صبر کنید اندروید آن‌ها را نمایه‌سازی کند و دوباره اسکن کنید. مان‌آدیو پوشه‌های Music، Downloads و پوشه‌های اشتراکی را می‌گردد.",
    "Songs you keep close" to "آهنگ‌های محبوب شما", "Tap the heart on any track or in the player to keep it here." to "برای افزودن آهنگ، قلب کنار آن یا در پخش‌کننده را بزنید.",
    "No favorites yet" to "هنوز آهنگ محبوبی ندارید", "Nothing played yet" to "هنوز چیزی پخش نشده", "Start a track and it will appear here." to "یک آهنگ پخش کنید تا اینجا نمایش داده شود.",
    "Your listening trail" to "تاریخچهٔ شنیدن", "Recently played" to "اخیراً پخش‌شده", "Recent" to "اخیر",
    "Your heaviest rotation" to "بیشترین پخش", "Most played" to "بیشترین پخش‌شده‌ها", "Listen for a while and your most played tracks collect here." to "با گوش‌دادن به موسیقی، آهنگ‌های پرتکرارتان اینجا جمع می‌شوند.",
    "Your playlists" to "فهرست‌های پخش شما", "New playlist" to "فهرست پخش تازه", "Create playlist" to "ساخت فهرست پخش",
    "Create" to "ساختن", "Cancel" to "لغو", "Save" to "ذخیره", "Playlist name" to "نام فهرست پخش",
    "Give this sequence a name." to "برای این فهرست نامی انتخاب کنید.", "Name a sequence, then add tracks from any menu." to "نام فهرست را وارد کنید و از منوی آهنگ‌ها، آن‌ها را اضافه کنید.",
    "No playlists yet" to "هنوز فهرست پخشی ندارید", "Create one and these tracks will be added right away." to "یکی بسازید تا این آهنگ‌ها بلافاصله به آن اضافه شوند.",
    "Play an album or use a track menu to add songs." to "یک آلبوم پخش کنید یا از منوی آهنگ‌ها، آن‌ها را اضافه کنید.",
    "Delete playlist?" to "فهرست پخش حذف شود؟", "Delete playlist" to "حذف فهرست پخش", "Delete" to "حذف",
    "Rename playlist" to "تغییر نام فهرست پخش", "Playlist options" to "گزینه‌های فهرست پخش",
    "Add to playlist" to "افزودن به فهرست پخش", "Add to queue" to "افزودن به صف پخش", "Play next" to "پخش بعدی",
    "Add album to queue" to "افزودن آلبوم به صف", "Add artist to queue" to "افزودن هنرمند به صف", "Add folder to queue" to "افزودن پوشه به صف",
    "Added to queue" to "به صف اضافه شد", "Added to favorites" to "به علاقه‌مندی‌ها اضافه شد", "Removed from favorites" to "از علاقه‌مندی‌ها برداشته شد",
    "Remove from favorites" to "حذف از علاقه‌مندی‌ها", "Remove from playlist" to "حذف از فهرست پخش", "Remove from queue" to "حذف از صف",
    "Shuffle songs" to "پخش تصادفی آهنگ‌ها", "Shuffle" to "پخش تصادفی", "Queue" to "صف پخش", "Nothing queued" to "صف پخش خالی است",
    "Now playing" to "در حال پخش", "NOW PLAYING" to "در حال پخش", "Nothing playing" to "چیزی در حال پخش نیست",
    "Track details" to "جزئیات آهنگ", "Track options" to "گزینه‌های آهنگ", "Share track" to "اشتراک‌گذاری آهنگ",
    "Go to album" to "رفتن به آلبوم", "Go to artist" to "رفتن به هنرمند", "Format" to "قالب", "Duration" to "مدت",
    "Size" to "حجم", "Year" to "سال", "Title" to "عنوان", "Track no." to "شمارهٔ آهنگ", "Media ID" to "شناسهٔ رسانه",
    "Folder" to "پوشه", "Album" to "آلبوم", "Artist" to "هنرمند", "Unknown Artist" to "هنرمند ناشناس",
    "Unknown" to "نامشخص", "Untitled" to "بدون عنوان", "Try again" to "تلاش دوباره", "Back" to "بازگشت",
    "Close" to "بستن", "Close player" to "بستن پخش‌کننده", "Next" to "بعدی", "Previous" to "قبلی", "Play" to "پخش", "Pause" to "مکث",
    "Repeat" to "تکرار", "Sleep" to "خواب", "Scan" to "اسکن", "Clear" to "پاک‌کردن", "Keep" to "نگه‌داشتن",
    "Pick a song from the library and the visualizer will come alive." to "آهنگی از کتابخانه پخش کنید تا نمایشگر صدا جان بگیرد.",
    "Could not open settings" to "تنظیمات باز نشد", "Music access is required" to "دسترسی به موسیقی لازم است",
    "No app can share this track" to "برنامه‌ای برای اشتراک‌گذاری این آهنگ پیدا نشد", "Artwork cache cleared" to "حافظهٔ تصویرها پاک شد",
    "Custom" to "سفارشی", "Off" to "خاموش",
    "Bars" to "میله‌ای", "Mirror" to "آینه‌ای", "Wave" to "موج", "Pulse" to "ضربان",
    "BARS" to "میله‌ای", "MIRROR" to "آینه‌ای", "WAVE" to "موج", "PULSE" to "ضربان",
    "Flat" to "یکنواخت", "Bass" to "بیس", "Vocal" to "صدای خواننده", "Electronic" to "الکترونیک",
    "Rock" to "راک", "Jazz" to "جاز", "Late night" to "آخر شب",
    "Still up?" to "هنوز بیداری؟", "Good morning." to "صبح بخیر.", "Good afternoon." to "روز بخیر.", "Good evening." to "شب بخیر.",
    "IranNastaliq" to "ایران نستعلیق", "English" to "English", "فارسی" to "فارسی", "Dark mode" to "حالت تیره", "Light mode" to "حالت روشن",
    "Choose language" to "انتخاب زبان", "Language" to "زبان", "Theme" to "پوسته",
    "Search the local library" to "جست‌وجو در کتابخانهٔ محلی", "SEARCH THE LOCAL LIBRARY" to "جست‌وجو در کتابخانهٔ محلی",
    "A blank sequence" to "یک فهرست خالی", "APPEARANCE" to "نمایش", "ALBUMS" to "آلبوم‌ها", "ARTISTS" to "هنرمندان",
    "FOLDERS" to "پوشه‌ها", "SONGS" to "آهنگ‌ها", "TRACK" to "آهنگ", "TRACKS" to "آهنگ‌ها", "EMPTY" to "خالی",
    "ABOUT" to "درباره", "BASS BOOST" to "تقویت‌کنندهٔ صدا", "PRESET" to "پیش‌تنظیم", "NOTIFICATION" to "اعلان",
    "NOW PLAYING" to "در حال پخش", "SCANNING" to "در حال اسکن", "VISUALIZER" to "نمایشگر صدا", "LIBRARY" to "کتابخانه",
    "Build a sequence for a late night, a long drive, or a single mood." to "برای شب طولانی، جاده یا حال‌وهوایی خاص، فهرستی بسازید.",
    "Five bands · bass boost" to "پنج باند · تقویت صدا", "Effects apply to the current audio session. Some Bluetooth outputs may ignore them." to "افکت‌ها روی جلسهٔ پخش فعلی اعمال می‌شوند. بعضی خروجی‌های بلوتوث ممکن است آن‌ها را نادیده بگیرند.",
    "Indexes on-device, in seconds" to "نمایه‌سازی روی دستگاه، در چند ثانیه", "LOCAL LIBRARY · OFFLINE BY DESIGN" to "کتابخانهٔ محلی · طراحی‌شده برای استفادهٔ آفلاین",
    "MediaStore scan · no file walking · on-device only" to "اسکن MediaStore · بدون پیمایش فایل‌ها · فقط روی دستگاه",
    "Works completely offline" to "کاملاً آفلاین کار می‌کند", "LOCAL / 001" to "محلی / ۰۰۱", "SMART LISTS UPDATE AS YOU LISTEN" to "فهرست‌های هوشمند هم‌زمان با شنیدن به‌روز می‌شوند",
    "START WITH" to "شروع کنید با", "LOCAL LIBRARY  ·  MANACODE" to "کتابخانهٔ محلی · ماناکد", "MANAUDIO · MANACODE" to "مان‌آدیو · ماناکد",
    "Manaudio builds a private index of the audio already on this device. No account, no cloud, no tracking." to "مان‌آدیو از موسیقی‌های همین دستگاه یک نمایهٔ خصوصی می‌سازد؛ بدون حساب، فضای ابری یا ردیابی.",
    "Allow music access" to "اجازهٔ دسترسی به موسیقی", "If this keeps happening, check that music access is enabled." to "اگر این مشکل ادامه داشت، فعال‌بودن دسترسی موسیقی را بررسی کنید.",
    "Cancel timer" to "لغو تایمر", "Cancel" to "لغو", "Create playlist" to "ساخت فهرست پخش", "Create one and these tracks will be added right away." to "فهرستی بسازید تا این آهنگ‌ها فوراً به آن اضافه شوند.",
    "Clear" to "پاک‌کردن", "Close player" to "بستن پخش‌کننده", "Delete" to "حذف", "Duration" to "مدت", "EQ" to "اکولایزر",
    "Empty" to "خالی", "Empty playlist" to "فهرست پخش خالی", "English" to "English", "Favorite" to "محبوب",
    "Format" to "قالب", "Go to artist" to "رفتن به هنرمند",
    "Keep" to "نگه‌داشتن", "Longest" to "طولانی‌ترین", "Library" to "کتابخانه", "MANAUDIO" to "مان‌آدیو", "Manaudio" to "مان‌آدیو",
    "Midnight Echo" to "پژواک نیمه‌شب", "More options" to "گزینه‌های بیشتر", "No plays counted yet" to "هنوز پخشی ثبت نشده",
    "Not available" to "در دسترس نیست", "Open playlist" to "بازکردن فهرست پخش", "Open settings" to "بازکردن تنظیمات",
    "Pause playback after a set time." to "پخش پس از مدت مشخص متوقف شود.",
    "Play next" to "پخش بعدی", "Playing next" to "در صف پخش بعدی", "Playlist created" to "فهرست پخش ساخته شد",
    "Preparing" to "در حال آماده‌سازی", "Reading MediaStore" to "در حال خواندن MediaStore", "Reads audio files only" to "فقط فایل‌های صوتی را می‌خواند",
    "Save" to "ذخیره", "Scan" to "اسکن", "Scanning now" to "در حال اسکن", "Share" to "اشتراک‌گذاری", "Sleep" to "خواب",
    "Sort songs" to "مرتب‌سازی آهنگ‌ها", "Start a track and it will appear here." to "آهنگی پخش کنید تا اینجا نمایش داده شود.",
    "Tap the heart on any track or in the player to keep it here." to "برای افزودن آهنگ، قلب کنار آن یا در پخش‌کننده را بزنید.",
    "The timer pauses playback and keeps the current track ready to resume." to "تایمر پخش را متوقف می‌کند و آهنگ فعلی را برای ادامه نگه می‌دارد.",
    "This item is no longer in the local library. It may have been moved or deleted." to "این مورد دیگر در کتابخانهٔ محلی نیست؛ شاید جابه‌جا یا حذف شده باشد.",
    "Track details unavailable" to "جزئیات آهنگ در دسترس نیست", "Try again" to "تلاش دوباره", "Unknown Artist" to "هنرمند ناشناس", "Untitled" to "بدون عنوان",
    "Year" to "سال", "Dark mode" to "حالت تیره", "Light mode" to "حالت روشن",
    "1 song" to "۱ آهنگ", "1 track" to "۱ قطعه", "1 album" to "۱ آلبوم", "1 playlist" to "۱ فهرست پخش", "1 result" to "۱ نتیجه",
    "Add to favorites" to "افزودن به علاقه‌مندی‌ها", "Add to queue" to "افزودن به صف پخش", "Added to favorites" to "به علاقه‌مندی‌ها اضافه شد",
    "Album unavailable" to "آلبوم در دسترس نیست", "Artist unavailable" to "هنرمند در دسترس نیست", "App settings" to "تنظیمات برنامه",
    "Cancel timer" to "لغو تایمر", "Create playlist" to "ساخت فهرست پخش", "Delete playlist" to "حذف فهرست پخش",
    "Empty" to "خالی", "Favorite" to "محبوب", "Longest" to "طولانی‌ترین", "Library unavailable" to "کتابخانه در دسترس نیست",
    "New" to "تازه", "Newest" to "جدیدترین", "Open playlist" to "بازکردن فهرست پخش", "Open settings" to "بازکردن تنظیمات",
    "Pause" to "مکث", "Playlist created" to "فهرست پخش ساخته شد", "Queue" to "صف پخش", "Recent" to "اخیر",
    "Scan again" to "اسکن دوباره", "Scanning now" to "در حال اسکن", "Share" to "اشتراک‌گذاری", "Sleep timer cancelled" to "تایمر خواب لغو شد",
    "Playlist" to "فهرست پخش", "Open any track menu and choose “Add to playlist” to begin building this playlist." to "برای ساخت این فهرست، منوی هر آهنگ را باز کنید و «افزودن به فهرست پخش» را بزنید.",
    "Removed from playlist" to "از فهرست پخش حذف شد", "YOUR MUSIC,\nUNTOUCHED." to "موسیقی شما،\nبی‌هیچ تغییری.",
    "just now" to "همین حالا", "never" to "هنوز ثبت نشده",
    "PERSONALIZATION" to "شخصی‌سازی", "Appearance" to "ظاهر", "Layout Studio" to "استودیوی چیدمان",
    "LANGUAGE" to "زبان",
    "Visualizer Lab" to "آزمایشگاه نمایشگر صدا", "Motion Studio" to "استودیوی حرکت", "Typography" to "تایپوگرافی",
    "Theme Profiles" to "پروفایل‌های پوسته", "Theme and accent controls" to "کنترل پوسته و رنگ تأکیدی",
    "Fine control over home and player composition" to "تنظیم دقیق چیدمان خانه و پخش‌کننده",
    "Choose a live visualizer style" to "انتخاب سبک نمایشگر زندهٔ صدا",
    "Keep motion calm or tune advanced effects" to "حرکت را آرام نگه دارید یا جلوه‌های پیشرفته را تنظیم کنید",
    "Persian and English text remain supported" to "پشتیبانی فارسی و انگلیسی حفظ می‌شود",
    "Saved locally and restored when you reopen MANAUDIO" to "محلی ذخیره می‌شود و با بازکردن دوبارهٔ مان‌آدیو برمی‌گردد",
    "Theme" to "پوسته", "Dark" to "تیره", "Light" to "روشن", "Accent color" to "رنگ تأکیدی",
    "Mono" to "تک‌رنگ", "Amber" to "کهربایی", "Blue" to "آبی", "Violet" to "بنفش", "Teal" to "سبزآبی",
    "Reduce motion details" to "حرکت کمتر و آرام‌تر", "Save profile" to "ذخیرهٔ پروفایل", "Rename" to "تغییر نام",
    "Rename profile" to "تغییر نام پروفایل", "Restore default" to "بازگردانی پیش‌فرض", "Profile name" to "نام پروفایل",
    "No saved profiles" to "پروفایلی ذخیره نشده", "Active profile" to "پروفایل فعال", "Active" to "فعال", "Use" to "انتخاب",
    "Preview" to "پیش‌نمایش", "Done" to "انجام شد",
    "SUPPORT" to "حمایت",
    "Support MANACODE" to "حمایت از MANACODE",
    "MANAUDIO is a free music player developed by MANACODE. If you enjoy using it, you can optionally support its continued development." to "MANAUDIO یک موزیک‌پلیر رایگان از MANACODE است. اگر از استفاده‌ی آن لذت می‌برید، می‌توانید به‌صورت اختیاری از ادامه‌ی توسعه‌ی آن حمایت کنید.",
    "Support methods will be available soon." to "روش‌های حمایت مالی به‌زودی در دسترس قرار خواهند گرفت.",
    "Background color" to "رنگ پس‌زمینه", "Choose a custom canvas color while preserving readable contrast." to "رنگ پس‌زمینه را با حفظ خوانایی متن انتخاب کنید.", "Deep graphite" to "ذغالی تیره",
    "Card surfaces" to "سطح کارت‌ها", "Tune card and panel colors independently from the page background." to "رنگ کارت‌ها و پنل‌ها را جدا از پس‌زمینه تنظیم کنید.", "Layered surfaces" to "سطوح لایه‌ای",
    "Text and icon colors" to "رنگ متن و آیکون", "Set primary and secondary text colors with an accessibility preview." to "رنگ متن اصلی و فرعی را همراه با پیش‌نمایش خوانایی تنظیم کنید.", "Silver · muted" to "نقره‌ای · ملایم",
    "Borders and corners" to "حاشیه و گوشه‌ها", "Adjust outline strength and corner radius across the interface." to "قدرت حاشیه و شعاع گوشه‌ها را در رابط تنظیم کنید.", "12 dp · subtle edge" to "۱۲ dp · حاشیهٔ ظریف",
    "Icon color" to "رنگ آیکون", "Set a dedicated icon tone independently from text." to "رنگ آیکون را جدا از متن تنظیم کنید.", "Soft silver" to "نقره‌ای ملایم",
    "Border style" to "سبک حاشیه", "Adjust outline color and strength across the interface." to "رنگ و شدت حاشیه را در رابط تنظیم کنید.", "Subtle edge" to "لبهٔ ظریف",
    "Corner radius" to "گردی گوشه", "Set consistent corner curves for cards and controls." to "گردی گوشهٔ کارت‌ها و کنترل‌ها را یکپارچه تنظیم کنید.", "12 dp" to "۱۲ dp",
    "Visual intensity" to "شدت بصری", "Fine-tune contrast, texture, and background ornament strength." to "کنتراست، بافت و شدت نقش پس‌زمینه را تنظیم کنید.", "Soft texture" to "بافت نرم",
    "Visual density" to "تراکم بصری", "Adjust visual element density while keeping text readable." to "تراکم عناصر بصری را با حفظ خوانایی متن تنظیم کنید.", "Comfortable spacing" to "فاصله‌گذاری راحت",
    "Home layout" to "چیدمان خانه", "Choose a compact or editorial home layout." to "چیدمان فشرده یا هنری صفحهٔ خانه را انتخاب کنید.", "Editorial" to "هنری",
    "Home card studio" to "استودیوی کارت خانه", "Choose card shapes, spacing, and artwork treatment." to "شکل کارت‌ها، فاصله‌ها و نمایش تصویر آلبوم را تنظیم کنید.", "Wide artwork cards" to "کارت‌های عریض تصویر",
    "Artwork size" to "اندازهٔ تصویر آلبوم", "Set precise artwork scale for album and track surfaces." to "اندازهٔ تصویر آلبوم و آهنگ را دقیق تنظیم کنید.", "Large · 1:1" to "بزرگ · ۱:۱",
    "Artwork placement" to "جایگاه تصویر آلبوم", "Adjust alignment and crop behavior for artwork." to "ترازبندی و نحوهٔ برش تصویر آلبوم را تنظیم کنید.", "Centered · fit" to "وسط · اندازه‌شده",
    "Mini player layout" to "چیدمان پخش‌کنندهٔ کوچک", "Choose compact, expanded, and artwork-led player layouts." to "چیدمان فشرده، باز یا تصویرمحور پخش‌کننده را انتخاب کنید.", "Compact with cover" to "فشرده با تصویر",
    "Now Playing layout" to "چیدمان در حال پخش", "Arrange artwork, metadata, queue controls, and visualizer." to "تصویر، اطلاعات، صف پخش و نمایشگر صدا را مرتب کنید.", "Artwork first" to "ابتدا تصویر",
    "Home sections" to "بخش‌های خانه", "Choose which supported sections appear on your home page." to "بخش‌هایی را که در صفحهٔ خانه نمایش داده می‌شوند انتخاب کنید.", "Recently added · albums" to "تازه‌افزوده · آلبوم‌ها",
    "Visualizer colors" to "رنگ‌های نمایشگر صدا", "Set a custom palette for bars, waves, and playback accents." to "رنگ میله‌ها، موج‌ها و نشانه‌های پخش را تنظیم کنید.", "Silver gradient" to "طیف نقره‌ای",
    "Sensitivity and intensity" to "حساسیت و شدت", "Tune response strength for the live audio visualizer." to "شدت واکنش نمایشگر زندهٔ صدا را تنظیم کنید.", "Balanced" to "متعادل",
    "Height and density" to "ارتفاع و تراکم", "Control visualizer height and the number of elements." to "ارتفاع نمایشگر و تعداد عناصر را کنترل کنید.", "24 elements · 64 dp" to "۲۴ عنصر · ۶۴ dp",
    "Visualizer speed and style" to "سرعت و سبک نمایشگر", "Adjust motion speed, decay, and rendering details." to "سرعت حرکت، افت موج و جزئیات نمایش را تنظیم کنید.", "Smooth decay" to "افت نرم",
    "Animation set" to "مجموعهٔ انیمیشن", "Choose a coordinated set of interface motion effects." to "مجموعه‌ای هماهنگ از حرکت‌های رابط را انتخاب کنید.", "Organic ink" to "جوهر ارگانیک",
    "Page transitions" to "انتقال بین صفحه‌ها", "Choose fades, short slides, or softer page transitions." to "محو، لغزش کوتاه یا انتقال نرم صفحه را انتخاب کنید.", "Fade + drift" to "محو + جابه‌جایی",
    "Animation speed" to "سرعت انیمیشن", "Set the duration and pacing of supported transitions." to "مدت و آهنگ انتقال‌های پشتیبانی‌شده را تعیین کنید.", "320 ms" to "۳۲۰ میلی‌ثانیه",
    "Motion range" to "دامنهٔ حرکت", "Adjust the distance and amplitude of ambient movement." to "فاصله و دامنهٔ حرکت پس‌زمینه را تنظیم کنید.", "Low" to "کم",
    "Font family" to "خانوادهٔ قلم", "Choose compatible fonts while retaining Persian and English shaping." to "قلم سازگار را با حفظ شکل‌دهی درست فارسی و انگلیسی انتخاب کنید.", "IranNastaliq · Sans" to "ایران‌نستعلیق · ساده",
    "Text size" to "اندازهٔ متن", "Set independent display and body text sizes." to "اندازهٔ تیتر و متن بدنه را جداگانه تعیین کنید.", "Body 14 sp" to "بدنه ۱۴ sp",
    "Font weight" to "ضخامت قلم", "Tune title and metadata weight for each supported font." to "ضخامت تیتر و اطلاعات را برای هر قلم تنظیم کنید.", "Regular · medium" to "معمولی · متوسط",
    "Text appearance" to "ظاهر متن", "Adjust letter spacing and metadata hierarchy." to "فاصلهٔ حروف و سلسله‌مراتب اطلاعات را تنظیم کنید.", "Quiet metadata" to "اطلاعات کم‌رنگ"
)
