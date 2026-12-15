package com.maryamworld.app.content

/**
 * All learning content of the app. To add an item: add one line here and (for a new picture)
 * one line in tools/images.tsv, then run tools/render_images.py.
 * The picture of an item is the drawable "e_<img>".
 */
data class Item(val id: String, val ar: String, val en: String, val fact: String? = null, val img: String = id, val color: Long? = null)
data class Category(val id: String, val title: String, val items: List<Item>)
data class Book(val id: String, val title: String, val categories: List<Category>) {
    val all: List<Item> get() = categories.flatMap { it.items }
}

object Content {
    val animals = Book("animals", "كتاب الحيوانات", listOf(Category("animals", "الحيوانات", listOf(
        Item("lion", "أسد", "Lion", "الأسد ملك الغابة، وزئيره يُسمع من بعيد."),
        Item("cat", "قطة", "Cat", "القطة تنظّف نفسها بلسانها كل يوم."),
        Item("dog", "كلب", "Dog", "الكلب صديق وفيّ ويعرف صاحبه من رائحته."),
        Item("horse", "حصان", "Horse", "الحصان يستطيع أن ينام وهو واقف."),
        Item("cow", "بقرة", "Cow", "البقرة تعطينا الحليب الذي نشربه."),
        Item("elephant", "فيل", "Elephant", "الفيل يشرب الماء بخرطومه الطويل."),
        Item("rabbit", "أرنب", "Rabbit", "الأرنب يحب الجزر وأذناه طويلتان."),
        Item("bird", "عصفور", "Bird", "العصفور يبني عشه من القش والأغصان."),
        Item("fish", "سمكة", "Fish", "السمكة تتنفس تحت الماء بخياشيمها."),
        Item("giraffe", "زرافة", "Giraffe", "الزرافة أطول حيوان، رقبتها طويلة جداً."),
        Item("sheep", "خروف", "Sheep", "الخروف يعطينا الصوف الدافئ."),
        Item("camel", "جمل", "Camel", "الجمل يصبر على العطش أياماً في الصحراء."),
        Item("chicken", "دجاجة", "Chicken", "الدجاجة تضع لنا البيض."),
        Item("duck", "بطة", "Duck", "البطة تسبح في الماء وتمشي على الأرض."),
        Item("monkey", "قرد", "Monkey", "القرد يتسلق الأشجار بسرعة ويحب الموز."),
        Item("bear", "دب", "Bear", "الدب ينام طوال الشتاء في كهفه."),
        Item("tiger", "نمر", "Tiger", "النمر له خطوط سوداء جميلة على جسمه."),
        Item("turtle", "سلحفاة", "Turtle", "السلحفاة تحمل بيتها على ظهرها."),
        Item("bee", "نحلة", "Bee", "النحلة تصنع لنا العسل اللذيذ."),
        Item("butterfly", "فراشة", "Butterfly", "الفراشة تطير من زهرة إلى زهرة."),
        Item("zebra", "حمار وحشي", "Zebra", "الحمار الوحشي مخطط بالأبيض والأسود."),
        Item("frog", "ضفدع", "Frog", "الضفدع يقفز عالياً ويعيش قرب الماء."),
        Item("fox", "ثعلب", "Fox", "الثعلب ذكي وذيله طويل كثيف."),
        Item("deer", "غزال", "Deer", "الغزال يركض بسرعة كبيرة."),
        Item("owl", "بومة", "Owl", "البومة تسهر في الليل وترى في الظلام."),
        Item("squirrel", "سنجاب", "Squirrel", "السنجاب يجمع البندق ويخبئه للشتاء."),
        Item("mouse", "فأر", "Mouse", "الفأر صغير ويحب الجبن."),
        Item("ant", "نملة", "Ant", "النملة صغيرة لكنها قوية ونشيطة."),
        Item("ladybug", "دعسوقة", "Ladybug", "الدعسوقة حمراء وعليها نقاط سوداء."),
        Item("rooster", "ديك", "Rooster", "الديك يصيح في الصباح: كوكو كوكو!"),
        Item("donkey", "حمار", "Donkey", "الحمار يحمل الأشياء الثقيلة ويساعد الفلاح."),
        Item("goat", "ماعز", "Goat", "الماعز يتسلق الصخور بمهارة."),
        Item("parrot", "ببغاء", "Parrot", "الببغاء ريشه ملوّن ويقلّد الكلام."),
        Item("peacock", "طاووس", "Peacock", "الطاووس يفتح ذيله الملوّن مثل المروحة."),
        Item("panda", "باندا", "Panda", "الباندا يحب أكل نبات الخيزران."),
        Item("kangaroo", "كنغر", "Kangaroo", "الكنغر يحمل صغيره في جيب على بطنه."),
        Item("hippo", "فرس النهر", "Hippo", "فرس النهر يحب أن يبقى في الماء طوال النهار."),
        Item("crocodile", "تمساح", "Crocodile", "التمساح يعيش في النهر وأسنانه كثيرة."),
        Item("snail", "حلزون", "Snail", "الحلزون يمشي ببطء ويحمل بيته على ظهره."),
        Item("penguin", "بطريق", "Penguin", "البطريق طائر لا يطير، لكنه يسبح جيداً."),
        Item("dolphin", "دلفين", "Dolphin", "الدلفين ذكي ويحب اللعب في البحر."),
        Item("whale", "حوت", "Whale", "الحوت أكبر حيوان في البحر."),
        Item("octopus", "أخطبوط", "Octopus", "الأخطبوط له ثماني أذرع."),
    ))))

    val home = Book("home", "أشياء حولنا", listOf(
        Category("family", "العائلة", listOf(
            Item("mom", "ماما", "Mom", "ماما تحبنا وتعتني بنا."), Item("dad", "بابا", "Dad", "بابا يحبنا ويلعب معنا."),
            Item("grandpa", "جدّ", "Grandpa", "نحترم جدّنا ونسمع حكاياته."), Item("grandma", "جدّة", "Grandma", "نزور جدّتنا ونفرحها."),
            Item("brother", "أخ", "Brother"), Item("sister", "أخت", "Sister"),
            Item("baby", "طفل رضيع", "Baby", "الطفل الرضيع صغير، نكلمه بهدوء ونحبه."),
        )),
        Category("house", "البيت", listOf(
            Item("door", "باب", "Door", "نطرق الباب قبل أن ندخل."), Item("chair", "كرسي", "Chair", "نجلس على الكرسي."),
            Item("sofa", "أريكة", "Sofa"), Item("key", "مفتاح", "Key", "بالمفتاح نفتح الباب."),
            Item("phone", "هاتف", "Phone"), Item("tv", "تلفزيون", "Television"),
            Item("lamp", "مصباح", "Lamp", "المصباح يضيء الغرفة في الليل."), Item("clock", "ساعة", "Clock", "الساعة تخبرنا بالوقت."),
            Item("window", "نافذة", "Window"),
            Item("table", "طاولة", "Table", "نجلس حول الطاولة لنأكل معاً."), Item("mirror", "مرآة", "Mirror", "نرى أنفسنا في المرآة."),
            Item("carpet", "سجادة", "Carpet"), Item("curtain", "ستارة", "Curtains"),
            Item("fan", "مروحة", "Fan", "المروحة تعطينا هواءً بارداً في الصيف."), Item("washer", "غسالة", "Washing machine", "الغسالة تغسل ملابسنا."),
        )),
        Category("kitchen", "المطبخ", listOf(
            Item("spoon", "ملعقة", "Spoon", "نأكل الحساء بالملعقة."), Item("cup", "كوب", "Cup"),
            Item("plate", "صحن", "Plate"), Item("fork", "شوكة", "Fork"),
            Item("teapot", "إبريق", "Teapot"), Item("bowl", "وعاء", "Bowl"),
            Item("fridge", "ثلاجة", "Fridge", "الثلاجة تحفظ الطعام بارداً."), Item("pot", "قدر", "Pot"),
            Item("milk", "حليب", "Milk", "الحليب يقوّي العظام والأسنان."), Item("bread", "خبز", "Bread"), Item("egg", "بيضة", "Egg"),
        )),
        Category("bedroom", "غرفة النوم", listOf(
            Item("bed", "سرير", "Bed", "نرتب سريرنا كل صباح."), Item("teddy", "دبدوب", "Teddy bear"),
            Item("clothes", "ملابس", "Clothes"), Item("shoes", "حذاء", "Shoes"),
            Item("socks", "جوارب", "Socks"), Item("dress", "فستان", "Dress"),
            Item("pillow", "وسادة", "Pillow"), Item("blanket", "بطانية", "Blanket", "البطانية تدفئنا في الشتاء."),
            Item("tshirt", "قميص", "T-shirt"), Item("pants", "بنطلون", "Pants"), Item("cap", "قبعة", "Cap"),
            Item("glasses", "نظارة", "Glasses"), Item("blocks", "مكعبات", "Blocks", "نبني بالمكعبات بيتاً وبرجاً."),
        )),
        Category("bathroom", "الحمام", listOf(
            Item("toothbrush", "فرشاة أسنان", "Toothbrush", "ننظف أسناننا مرتين كل يوم."), Item("soap", "صابون", "Soap", "نغسل أيدينا بالماء والصابون."),
            Item("bathtub", "حوض الاستحمام", "Bathtub"), Item("shower", "دُش", "Shower"), Item("tissue", "مناديل", "Tissue"),
            Item("towel", "منشفة", "Towel", "ننشف أيدينا بالمنشفة."), Item("comb", "مشط", "Comb", "نسرّح شعرنا بالمشط."),
        )),
        Category("school", "المدرسة", listOf(
            Item("bag", "حقيبة", "Bag"), Item("pencil", "قلم", "Pencil", "نكتب ونرسم بالقلم."), Item("books", "كتب", "Books"),
            Item("crayon", "ألوان", "Crayons"), Item("ruler", "مسطرة", "Ruler"), Item("school", "مدرسة", "School"),
            Item("notebook", "دفتر", "Notebook"), Item("eraser", "ممحاة", "Eraser"),
        )),
        Category("street", "الشارع والمواصلات", listOf(
            Item("car", "سيارة", "Car"), Item("bus", "حافلة", "Bus", "الحافلة تنقل الكثير من الناس."), Item("airplane", "طائرة", "Airplane", "الطائرة تطير في السماء."),
            Item("bicycle", "دراجة", "Bicycle"), Item("train", "قطار", "Train"), Item("ship", "سفينة", "Ship"),
            Item("trafficlight", "إشارة المرور", "Traffic light", "الأحمر: قف. الأخضر: امشِ."), Item("ambulance", "سيارة إسعاف", "Ambulance"),
            Item("truck", "شاحنة", "Truck"), Item("firetruck", "سيارة إطفاء", "Fire truck", "رجال الإطفاء يساعدون الناس."), Item("helicopter", "مروحية", "Helicopter"),
        )),
        Category("park", "الحديقة", listOf(
            Item("ball", "كرة", "Ball"), Item("kite", "طائرة ورقية", "Kite"), Item("slide", "زحليقة", "Slide"),
            Item("swing", "أرجوحة", "Swing"), Item("balloon", "بالون", "Balloon"),
        )),
        Category("body", "جسمي", listOf(
            Item("eye", "عين", "Eye", "نرى بعيوننا."), Item("ear", "أذن", "Ear", "نسمع بآذاننا."), Item("nose", "أنف", "Nose", "نشم بأنفنا."),
            Item("mouth", "فم", "Mouth"), Item("hand", "يد", "Hand"), Item("foot", "قدم", "Foot"), Item("tooth", "سن", "Tooth"),
        )),
    ))

    val plants = Book("plants", "حديقة النباتات", listOf(
        Category("fruits", "الفواكه", listOf(
            Item("apple", "تفاحة", "Apple", "التفاحة مفيدة لأسناننا."), Item("banana", "موزة", "Banana"), Item("orange", "برتقالة", "Orange"),
            Item("grapes", "عنب", "Grapes"), Item("strawberry", "فراولة", "Strawberry"), Item("watermelon", "بطيخ", "Watermelon", "البطيخ فيه ماء كثير ويروي العطش."),
            Item("pear", "كمثرى", "Pear"), Item("lemon", "ليمون", "Lemon", "الليمون طعمه حامض."), Item("peach", "خوخ", "Peach"), Item("cherries", "كرز", "Cherries"),
        )),
        Category("vegetables", "الخضروات", listOf(
            Item("carrot", "جزرة", "Carrot", "الجزر مفيد للعيون."), Item("tomato", "طماطم", "Tomato"), Item("cucumber", "خيار", "Cucumber"),
            Item("potato", "بطاطا", "Potato"), Item("onion", "بصل", "Onion"), Item("corn", "ذرة", "Corn"),
            Item("eggplant", "باذنجان", "Eggplant"), Item("pepper", "فلفل", "Pepper"),
        )),
        Category("flowers", "النباتات والزهور", listOf(
            Item("rose", "وردة", "Rose"), Item("tree", "شجرة", "Tree", "الشجرة تعطينا الظل والهواء النظيف."), Item("palm", "نخلة", "Palm tree", "النخلة تعطينا التمر."),
            Item("cactus", "صبار", "Cactus"), Item("sunflower", "عباد الشمس", "Sunflower", "زهرة عباد الشمس تتجه نحو الشمس."),
            Item("tulip", "توليب", "Tulip"), Item("leaf", "ورقة شجر", "Leaf"), Item("mushroom", "فطر", "Mushroom"),
        )),
        Category("colors", "الألوان", listOf(
            Item("color_red", "أحمر", "Red", color = 0xFFE94B3C), Item("color_yellow", "أصفر", "Yellow", color = 0xFFFFC94A),
            Item("color_blue", "أزرق", "Blue", color = 0xFF3F7FE0), Item("color_green", "أخضر", "Green", color = 0xFF3CC6A8),
            Item("color_purple", "بنفسجي", "Purple", color = 0xFF8E7CDB), Item("color_orange", "برتقالي", "Orange", color = 0xFFFF9F45),
            Item("color_pink", "وردي", "Pink", color = 0xFFFF8FB1), Item("color_brown", "بني", "Brown", color = 0xFF8B5A3C),
            Item("color_black", "أسود", "Black", color = 0xFF2B2B2B), Item("color_white", "أبيض", "White", color = 0xFFFFFFFF),
            Item("color_gray", "رمادي", "Gray", color = 0xFF9E9E9E), Item("color_sky", "سماوي", "Sky blue", color = 0xFF7CCBF5),
            Item("color_navy", "كحلي", "Navy blue", color = 0xFF233C7A), Item("color_gold", "ذهبي", "Gold", color = 0xFFE3B23C),
            Item("color_silver", "فضي", "Silver", color = 0xFFC4C8CF), Item("color_turquoise", "تركوازي", "Turquoise", color = 0xFF2EC4C0),
        )),
    ))

    /** Colours that look alike: never shown together as choices. */
    val similarColors = listOf(
        setOf("color_yellow", "color_gold", "color_orange"), setOf("color_blue", "color_sky", "color_navy", "color_turquoise"),
        setOf("color_green", "color_turquoise"), setOf("color_gray", "color_silver", "color_white"), setOf("color_black", "color_navy"),
        setOf("color_pink", "color_red"), setOf("color_purple", "color_navy"), setOf("color_brown", "color_orange"),
    )

    /** "كلمات جميلة" – Islamic manners and polite words. */
    val phrases = Book("phrases", "كلمات جميلة", listOf(Category("phrases", "كلمات جميلة", listOf(
        Item("ph_bismillah", "بسم الله الرحمن الرحيم", "In the name of Allah", "نقولها قبل أن نأكل أو نشرب.", img = "plate"),
        Item("ph_alhamdulillah", "الحمد لله", "Praise be to Allah", "نقولها بعد أن ننتهي من الطعام.", img = "cookie"),
        Item("ph_morning", "صباح الخير يا ماما، صباح الخير يا بابا", "Good morning", "نقولها عندما نستيقظ.", img = "sunrise"),
        Item("ph_night", "تصبحون على خير", "Good night", "نقولها قبل أن ننام.", img = "crescent"),
        Item("ph_salam", "السلام عليكم", "Peace be upon you", "نقولها عندما نقابل الناس.", img = "wave_hand"),
        Item("ph_thanks", "شكراً", "Thank you", "نقولها عندما يعطينا أحد شيئاً.", img = "gift"),
        Item("ph_please", "من فضلك", "Please", "نقولها عندما نطلب شيئاً.", img = "juice"),
        Item("ph_sorry", "أنا آسف", "I am sorry", "نقولها عندما نخطئ.", img = "heart"),
    ))))

    val ramadan = Book("ramadan", "رمضان والعيد", listOf(
        Category("ramadan", "رمضان", listOf(
            Item("ram_crescent", "هلال رمضان", "Ramadan crescent", "نرى الهلال فيبدأ شهر رمضان.", img = "crescent"),
            Item("lantern", "فانوس", "Lantern", "نزيّن البيت بالفوانيس الملوّنة في رمضان."),
            Item("dates", "تمر", "Dates", "نفطر على التمر والماء."),
            Item("iftar", "الإفطار", "Iftar", "عند المغرب تجتمع العائلة على مائدة الإفطار."),
            Item("suhoor", "السحور", "Suhoor", "نأكل السحور قبل الفجر لنقوى على الصيام."),
            Item("mosque", "المسجد", "Mosque", "نذهب إلى المسجد لنصلّي."),
            Item("charity", "الصدقة", "Charity", "نشارك طعامنا مع الفقراء والمحتاجين."),
        )),
        Category("eid", "العيد", listOf(
            Item("eid_clothes", "ثياب العيد", "Eid clothes", "نلبس الثياب الجديدة في صباح العيد."),
            Item("kleicha", "كليجة", "Kleicha", "الكليجة حلوى عراقية لذيذة نأكلها في العيد."),
            Item("eidiya", "العيدية", "Eidiya", "يعطي الكبارُ الصغارَ العيدية في العيد."),
            Item("eid_swing", "مراجيح العيد", "Eid swings", "نلعب في المراجيح مع أصدقائنا.", img = "swing"),
        )),
        Category("ramadan_words", "كلمات رمضان والعيد", listOf(
            Item("ph_ramadan_kareem", "رمضان كريم", "Ramadan Kareem", "نقولها لنهنّئ بعضنا بشهر رمضان.", img = "crescent"),
            Item("ph_iftar_dua", "اللهم لك صمت وعلى رزقك أفطرت", "O Allah, for You I fasted", "دعاء نقوله عند الإفطار.", img = "dates"),
            Item("ph_eid_mubarak", "عيدكم مبارك", "Eid Mubarak", "نقولها لنهنّئ بعضنا بالعيد.", img = "gift"),
            Item("ph_taqabbal", "تقبّل الله منا ومنكم", "May Allah accept from us and you", "نقولها في العيد بعد الصيام.", img = "mosque"),
        )),
    ))

    val books = listOf(animals, home, plants, phrases, ramadan).associateBy { it.id }

    /** Arabic letters: letter, name, example word, picture. */
    /** Animals with a real sound in assets/sounds/<id>.mp3 (a test checks every file is there). */
    val animalSounds = setOf("lion", "cat", "dog", "horse", "cow", "elephant", "bird", "sheep", "camel", "chicken", "duck", "monkey", "bear", "tiger", "bee", "frog")

    data class Letter(val char: String, val name: String, val word: String, val img: String)
    val arLetters = listOf(
        Letter("أ", "ألف", "أرنب", "rabbit"), Letter("ب", "باء", "بطة", "duck"), Letter("ت", "تاء", "تفاحة", "apple"),
        Letter("ث", "ثاء", "ثعلب", "fox"), Letter("ج", "جيم", "جمل", "camel"), Letter("ح", "حاء", "حصان", "horse"),
        Letter("خ", "خاء", "خروف", "sheep"), Letter("د", "دال", "دب", "bear"), Letter("ذ", "ذال", "ذرة", "corn"),
        Letter("ر", "راء", "رسالة", "envelope"), Letter("ز", "زاي", "زرافة", "giraffe"), Letter("س", "سين", "سمكة", "fish"),
        Letter("ش", "شين", "شمس", "sun"), Letter("ص", "صاد", "صاروخ", "rocket"), Letter("ض", "ضاد", "ضفدع", "frog"),
        Letter("ط", "طاء", "طائرة", "airplane"), Letter("ظ", "ظاء", "ظبي", "deer"), Letter("ع", "عين", "عنب", "grapes"),
        Letter("غ", "غين", "غيمة", "cloud"), Letter("ف", "فاء", "فيل", "elephant"), Letter("ق", "قاف", "قطة", "cat"),
        Letter("ك", "كاف", "كلب", "dog"), Letter("ل", "لام", "ليمون", "lemon"), Letter("م", "ميم", "موزة", "banana"),
        Letter("ن", "نون", "نحلة", "bee"), Letter("ه", "هاء", "هلال", "crescent"), Letter("و", "واو", "وردة", "rose"),
        Letter("ي", "ياء", "يد", "hand"),
    )
    /** Where animals live (science). */
    val habitats: Map<String, List<String>> = linkedMapOf(
        "sea" to listOf("fish", "turtle", "dolphin", "whale", "octopus"),
        "farm" to listOf("cow", "sheep", "chicken", "horse", "duck", "rabbit", "rooster", "donkey", "goat"),
        "forest" to listOf("lion", "tiger", "monkey", "elephant", "giraffe", "zebra", "bear", "fox", "deer", "owl", "squirrel", "panda", "parrot"),
        "desert" to listOf("camel"),
    )
    val habitatNames = mapOf("sea" to "🌊 البحر", "farm" to "🐄 المزرعة", "forest" to "🌳 الغابة", "desert" to "🏜️ الصحراء")
    /** Said after the right answer (each has its own recording). */
    val habitatSay = mapOf("sea" to "يعيش في البحر", "farm" to "يعيش في المزرعة", "forest" to "يعيش في الغابة", "desert" to "يعيش في الصحراء")
    fun habitatOf(id: String): String? = habitats.entries.firstOrNull { id in it.value }?.key

    /** The five senses: the question and the body part that answers it. */
    data class Sense(val img: String, val question: String)
    val senses = listOf(
        Sense("eye", "بماذا نرى؟"), Sense("ear", "بماذا نسمع؟"), Sense("nose", "بماذا نشمّ؟"),
        Sense("mouth", "بماذا نتذوّق؟"), Sense("hand", "بماذا نلمس؟"),
    )

    /** The three short vowels. [code] names the recording: syl_ar_<letter>_<code>. */
    enum class Haraka(val mark: String, val ar: String, val code: String) {
        FATHA("\u064E", "فتحة", "a"), KASRA("\u0650", "كسرة", "i"), DAMMA("\u064F", "ضمة", "u"),
    }
    /** The letter's sound with a short vowel: بَ بِ بُ (alif with kasra is written إِ). */
    fun syllable(index: Int, h: Haraka): String {
        val c = arLetters[index].char
        return (if (c == "أ" && h == Haraka.KASRA) "إ" else c) + h.mark
    }
    /** Letters that never join the letter after them, so they keep one shape. */
    private val nonJoining = setOf("أ", "د", "ذ", "ر", "ز", "و")
    /** How the letter looks at the start, middle and end of a word. */
    fun letterForms(c: String): List<String> =
        if (c in nonJoining) listOf(c, "ـ$c", "ـ$c") else listOf("$c\u0640", "\u0640$c\u0640", "\u0640$c")

    val enLetters = listOf(
        Letter("A", "A", "Apple", "apple"), Letter("B", "B", "Ball", "ball"), Letter("C", "C", "Cat", "cat"), Letter("D", "D", "Dog", "dog"),
        Letter("E", "E", "Egg", "egg"), Letter("F", "F", "Fish", "fish"), Letter("G", "G", "Grapes", "grapes"), Letter("H", "H", "Horse", "horse"),
        Letter("I", "I", "Ice cream", "icecream"), Letter("J", "J", "Juice", "juice"), Letter("K", "K", "Kite", "kite"), Letter("L", "L", "Lion", "lion"),
        Letter("M", "M", "Moon", "crescent"), Letter("N", "N", "Nose", "nose"), Letter("O", "O", "Orange", "orange"), Letter("P", "P", "Pencil", "pencil"),
        Letter("Q", "Q", "Queen", "queen"), Letter("R", "R", "Rabbit", "rabbit"), Letter("S", "S", "Sun", "sun"), Letter("T", "T", "Tree", "tree"),
        Letter("U", "U", "Umbrella", "umbrella"), Letter("V", "V", "Van", "van"), Letter("W", "W", "Watch", "watch"), Letter("X", "X", "Box", "box"),
        Letter("Y", "Y", "Yo-yo", "yoyo"), Letter("Z", "Z", "Zebra", "zebra"),
    )

    val arNumberNames = listOf("صفر", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة", "عشرة",
        "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر", "ستة عشر", "سبعة عشر", "ثمانية عشر", "تسعة عشر", "عشرون")
    val enNumberNames = listOf("zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen", "twenty")

    /** Short words for "رتب الحروف" (spelling by tapping letters in order). */
    data class SpellWord(val word: String, val letters: List<String>, val img: String, val en: Boolean)
    val spellWords = listOf(
        SpellWord("باب", listOf("ب", "ا", "ب"), "door", false), SpellWord("فيل", listOf("ف", "ي", "ل"), "elephant", false),
        SpellWord("دب", listOf("د", "ب"), "bear", false), SpellWord("بطة", listOf("ب", "ط", "ة"), "duck", false),
        SpellWord("يد", listOf("ي", "د"), "hand", false), SpellWord("قطة", listOf("ق", "ط", "ة"), "cat", false),
        SpellWord("شمس", listOf("ش", "م", "س"), "sun", false), SpellWord("جمل", listOf("ج", "م", "ل"), "camel", false),
        SpellWord("CAT", listOf("C", "A", "T"), "cat", true), SpellWord("DOG", listOf("D", "O", "G"), "dog", true),
        SpellWord("SUN", listOf("S", "U", "N"), "sun", true), SpellWord("BUS", listOf("B", "U", "S"), "bus", true),
        SpellWord("EGG", listOf("E", "G", "G"), "egg", true), SpellWord("CUP", listOf("C", "U", "P"), "cup", true),
    )

    /** "اختر التصرف الصحيح" – manners situations. Picture = drawable "s_manner_<index>". */
    data class Manner(val question: String, val right: String, val wrong: String, val say: String)
    val manners = listOf(
        Manner("مريم ستأكل الطعام. ماذا تقول قبل الأكل؟", "بسم الله الرحمن الرحيم", "تبدأ الأكل بدون كلام", "قبل الطعام نقول: بسم الله الرحمن الرحيم"),
        Manner("انتهت مريم من الطعام. ماذا تقول؟", "الحمد لله", "تترك الصحن وتذهب", "بعد الطعام نقول: الحمد لله"),
        Manner("استيقظت مريم في الصباح. ماذا تقول لماما وبابا؟", "صباح الخير يا ماما، صباح الخير يا بابا", "لا تقول شيئاً", "في الصباح نقول: صباح الخير"),
        Manner("حان وقت النوم. ماذا تقول مريم لعائلتها؟", "تصبحون على خير", "تصرخ: لا أريد أن أنام!", "قبل النوم نقول: تصبحون على خير"),
        Manner("قابلت مريم جارتها. ماذا تقول؟", "السلام عليكم", "تمشي ولا تنظر إليها", "عندما نقابل الناس نقول: السلام عليكم"),
        Manner("أعطت الجدة مريم هدية. ماذا تقول؟", "شكراً يا جدتي", "تأخذها وتركض", "عندما نأخذ شيئاً نقول: شكراً"),
        Manner("تريد مريم ماءً من ماما. كيف تطلب؟", "من فضلك يا ماما، أريد ماءً", "ماء! الآن!", "عندما نطلب شيئاً نقول: من فضلك"),
        Manner("قبل الأكل، ماذا تفعل مريم بيديها؟", "تغسلهما بالماء والصابون", "تأكل بيدين متسختين", "نغسل أيدينا قبل الأكل"),
        Manner("قبل النوم، ماذا تفعل مريم؟", "تنظّف أسنانها بالفرشاة", "تنام وأسنانها متسخة", "ننظف أسناننا قبل النوم"),
        Manner("كسرت مريم الكوب بالخطأ. ماذا تفعل؟", "تقول الصدق لماما وتعتذر", "تخبئه وتقول: لست أنا", "نقول الصدق دائماً"),
        Manner("باب غرفة بابا مغلق. ماذا تفعل مريم؟", "تطرق الباب وتستأذن", "تدخل فوراً بدون استئذان", "نستأذن قبل أن ندخل"),
        Manner("أخوها الصغير يريد اللعب معها. ماذا تفعل؟", "تشاركه الألعاب وتتعاون معه", "تأخذ كل الألعاب وحدها", "نتشارك ونتعاون مع الآخرين"),
        Manner("جاءت الجدة لزيارتهم. ماذا تفعل مريم؟", "تسلّم عليها باحترام وتجلسها", "تبقى تلعب ولا تهتم", "نحترم الكبير ونرحب به"),
    )

    data class StoryQ(val q: String, val options: List<String>, val answer: Int)
    /** [iraqi]: told in our Iraqi dialect (its own shelf in the library). */
    data class Story(val id: String, val title: String, val cover: String, val bedtime: Boolean, val pages: List<String>, val questions: List<StoryQ>, val lesson: String, val iraqi: Boolean = false)
    val stories = listOf(
        Story("rabbit", "الأرنب الصادق", "rabbit", false, listOf(
            "في الغابة الخضراء، كان هناك أرنب صغير اسمه فرفور.",
            "كان فرفور يلعب بالكرة، فكسر جرّة جارته السلحفاة بالخطأ.",
            "خاف فرفور قليلاً، لكنه ذهب إلى السلحفاة وقال: أنا آسف، أنا كسرتها.",
            "ابتسمت السلحفاة وقالت: شكراً لأنك صادق، هيا نصلحها معاً."),
            listOf(StoryQ("من كسر الجرّة؟", listOf("فرفور", "السلحفاة", "العصفور"), 0), StoryQ("ماذا فعل فرفور؟", listOf("قال الصدق", "هرب", "اختبأ"), 0)),
            "الصدق"),
        Story("help", "مريم تساعد ماما", "basket", false, listOf(
            "كانت ألعاب مريم مبعثرة في كل مكان في الغرفة.",
            "قالت ماما: يا مريم، هل تساعدينني في ترتيب الغرفة؟",
            "قالت مريم: نعم يا ماما! ووضعت الألعاب في الصندوق واحدة واحدة.",
            "قالت ماما: شكراً يا مريم، أنتِ بطلة! وصارت الغرفة جميلة ونظيفة."),
            listOf(StoryQ("أين وضعت مريم الألعاب؟", listOf("في الصندوق", "تحت السرير", "في المطبخ"), 0), StoryQ("ماذا قالت ماما في النهاية؟", listOf("شكراً", "لماذا؟", "اذهبي"), 0)),
            "مساعدة الأهل"),
        Story("lion", "الأسد والفأر", "lion", false, listOf(
            "كان الأسد نائماً تحت الشجرة في يوم حار.",
            "مرّ فأر صغير فأيقظه، فغضب الأسد، لكنه سامحه وتركه يذهب.",
            "في يوم آخر، وقع الأسد في شبكة ولم يستطع الخروج.",
            "جاء الفأر وقرض الشبكة بأسنانه حتى خرج الأسد. فصارا صديقين."),
            listOf(StoryQ("من ساعد الأسد؟", listOf("الفأر", "الفيل", "النمر"), 0), StoryQ("أين وقع الأسد؟", listOf("في شبكة", "في النهر", "في البيت"), 0)),
            "مساعدة الآخرين"),
        Story("clean", "سامي يحب النظافة", "soap", false, listOf(
            "لعب سامي بالكرة في الحديقة حتى اتسخت يداه.",
            "قبل الطعام، غسل سامي يديه بالماء والصابون.",
            "وفي الليل، نظّف أسنانه بالفرشاة قبل النوم.",
            "قالت ماما: ما أجملك يا سامي وأنت نظيف!"),
            listOf(StoryQ("متى غسل سامي يديه؟", listOf("قبل الطعام", "بعد النوم", "لم يغسلهما"), 0), StoryQ("بماذا نظّف أسنانه؟", listOf("بالفرشاة", "بالمنشفة", "بالملعقة"), 0)),
            "النظافة"),
        Story("ants", "النمل المتعاون", "ant", false, listOf(
            "في يوم مشمس، خرجت مجموعة من النمل تبحث عن الطعام.",
            "وجدت النملات قطعة خبز كبيرة جداً.",
            "لم تستطع نملة واحدة حملها، فتعاونت النملات كلها معاً.",
            "وصلت قطعة الخبز إلى البيت، وفرح النمل بالتعاون."),
            listOf(StoryQ("ماذا وجد النمل؟", listOf("قطعة خبز", "تفاحة", "كرة"), 0), StoryQ("كيف حملوا الخبز؟", listOf("بالتعاون", "نملة وحدها", "تركوه"), 0)),
            "التعاون"),
        Story("moon", "القمر النعسان", "crescent", true, listOf(
            "في السماء الهادئة، كان القمر الصغير يتثاءب.",
            "قالت النجوم: نم يا قمر، لقد أضأت السماء كل الليل.",
            "قالت البومة بصوت هادئ: تصبح على خير يا قمر.",
            "أغمض القمر عينيه، ونام الجميع بسلام. تصبحون على خير."),
            listOf(StoryQ("من كان يتثاءب؟", listOf("القمر", "الشمس", "الأرنب"), 0)), "النوم المبكر"),
        Story("star", "النجمة الصغيرة", "star", true, listOf(
            "كانت هناك نجمة صغيرة تلمع في السماء كل ليلة.",
            "في ليلة غائمة، حزنت النجمة لأن الغيوم غطّتها.",
            "قال لها القمر: لا تحزني، الغيوم ستذهب، وستلمعين من جديد.",
            "ذهبت الغيوم، ولمعت النجمة، ثم نامت سعيدة."),
            listOf(StoryQ("ماذا غطّى النجمة؟", listOf("الغيوم", "الشمس", "الأشجار"), 0)), "الصبر"),
        // حكايات بلهجتنا العراقية
        Story("iq_ball", "مريم والطوبة", "ball", false, listOf(
            "مريم عدها طوبة حلوة، وتلعب بيها بالحديقة يم البيت.",
            "إجه صديقها علي، وگال: مريم، أگدر ألعب وياچ؟",
            "مريم فكّرت شوية، وگالت: أكيد! تعال نلعب سوا.",
            "صارت اللعبة أحلى، وضحكوا هواية. اللعب ويّا الأصدقاء يفرّح."),
            listOf(StoryQ("شنو كان عند مريم؟", listOf("طوبة", "سيارة", "كتاب"), 0), StoryQ("شنو سوّت مريم ويّا علي؟", listOf("لعبت وياه", "زعلت", "راحت للبيت"), 0)),
            "المشاركة", iraqi = true),
        Story("iq_cat", "البزونة الجوعانة", "cat", false, listOf(
            "بيوم بارد، سمعت مريم صوت: مياو مياو، يم باب البيت.",
            "طلعت تشوف، لگت بزونة صغيرة بردانة وجوعانة.",
            "گالت مريم لماما: ماما، خلّي ننطيها شوية حليب.",
            "شربت البزونة الحليب ونامت دافية. مريم فرحت لأن ساعدت البزونة."),
            listOf(StoryQ("منو لگت مريم يم الباب؟", listOf("بزونة", "چلب", "عصفور"), 0), StoryQ("شنو نطوا للبزونة؟", listOf("حليب", "عصير", "خبز"), 0)),
            "الرحمة بالحيوانات", iraqi = true),
        // رمضان والعيد
        Story("ramadan", "مريم تصوم", "lantern", false, listOf(
            "جاء شهر رمضان، وزيّنت مريم البيت بالفوانيس الملوّنة.",
            "قالت ماما: الصغار يصومون نصف يوم، حتى يتعلّموا الصبر.",
            "صامت مريم حتى الظهر، ثم أكلت وشكرت الله.",
            "وعند المغرب، جلست العائلة كلها على مائدة الإفطار، وأكلوا التمر معاً."),
            listOf(StoryQ("بماذا زيّنت مريم البيت؟", listOf("بالفوانيس", "بالأشجار", "بالكتب"), 0), StoryQ("بماذا بدأت العائلة الإفطار؟", listOf("بالتمر", "بالبطيخ", "بالخبز"), 0)),
            "الصبر والشكر"),
        Story("eid", "العيد السعيد", "gift", false, listOf(
            "في صباح العيد، لبست مريم ثوبها الجديد وفرحت كثيراً.",
            "ذهبت مع بابا وماما لزيارة جدّو وعمّتها.",
            "أعطاها جدّو العيدية، وأكلت الكليجة اللذيذة.",
            "ولعبت مع ليان وأبو الحسن في المراجيح. عيدكم مبارك!"),
            listOf(StoryQ("ماذا أكلت مريم في العيد؟", listOf("الكليجة", "الشوربة", "الرز"), 0), StoryQ("مع من لعبت مريم؟", listOf("مع ليان وأبو الحسن", "مع القطة", "وحدها"), 0)),
            "صلة الرحم وفرحة العيد"),
    )

    /** Ramadan and Eid stories: their own shelf in the library, also opened from «رمضان والعيد». */
    val seasonStories = setOf("ramadan", "eid")

    /** "ساعد ماما وبابا" – safe tidy-up tasks only (no fire, knives, electricity or cleaning products). */
    data class Task(val id: String, val title: String, val ask: String, val items: List<String>, val target: String, val targetName: String)
    val tasks = listOf(
        Task("toys", "ترتيب الألعاب", "ترتيب الألعاب", listOf("teddy", "car", "ball", "yoyo", "puzzle", "balloon"), "box", "الصندوق"),
        Task("clothes", "ترتيب الملابس", "وضع الملابس في السلة", listOf("clothes", "dress", "socks", "pants", "cap"), "basket", "سلة الملابس"),
        Task("table", "ترتيب المائدة", "ترتيب المائدة", listOf("spoon", "cup", "bread", "apple", "juice"), "plate", "المائدة"),
        Task("books", "ترتيب الكتب", "وضع الكتب في الحقيبة", listOf("book_red", "book_green", "book_blue", "book_orange", "pencil"), "bag", "الحقيبة"),
    )
}
