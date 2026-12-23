"""Builds the recording list for the app: design/audio/manifest.tsv and design/audio/README.md.
Every row: batch, key, lang, text.  Mirrors content/VoiceLines.kt (a unit test checks they agree).
Run from the repo root:  python3 tools/audio_manifest.py"""
import re, os
SRC = "app/src/main/java/com/maryamworld/app/content/"
content = open(SRC + "Content.kt", encoding="utf-8").read()
voice = open(SRC + "VoiceLines.kt", encoding="utf-8").read()

def block(name):
    i = content.index(f"val {name} ="); j = content.find("\n    val ", i + 10)
    return content[i:j if j > 0 else len(content)]

def items(name):
    return re.findall(r'Item\("(\w+)", "([^"]+)", "([^"]+)"', block(name))

letters_ar = re.findall(r'Letter\("([^"]+)", "([^"]+)", "([^"]+)", "\w+"\)', block("arLetters"))
letters_en = re.findall(r'Letter\("([^"]+)", "([^"]+)", "([^"]+)", "\w+"\)', block("enLetters"))
ar_nums = re.findall(r'"([^"]+)"', block("arNumberNames"))[0:21]
en_nums = re.findall(r'"([^"]+)"', block("enNumberNames"))[0:21]
manners = re.findall(r'Manner\("([^"]+)", "[^"]+", "[^"]+", "([^"]+)"\)', block("manners"))
stories = []
for m in re.finditer(r'Story\("(\w+)", "([^"]+)", "\w+", (?:true|false), listOf\((.*?)\),\s*listOf\((.*?)\)\s*,\s*"([^"]+)"(, iraqi = true)?\)', block("stories"), re.S):
    sid, title, pages, qs, lesson, iraqi = m.groups()
    stories.append((sid, title, re.findall(r'"([^"]+)"', pages), re.findall(r'StoryQ\("([^"]+)"', qs), lesson, bool(iraqi)))
maryam_block = voice[voice.index("val maryam = listOf("):voice.index("data class P(")]
maryam = re.findall(r'"(\w+)" to "([^"]+)"', maryam_block)
parts = re.findall(r'P\("(\w+)", "(ar|en)", "([^"]+)"\)', voice)

rows = []
def add(batch, key, lang, text): rows.append((batch, key, lang, text))
def chunked(prefix, entries, size=15):
    for n in range(0, len(entries), size):
        b = f"{prefix}_{n // size + 1}" if len(entries) > size else prefix
        for key, lang, text in entries[n:n + size]: add(b, key, lang, text)

chunked("maryam", [(k, "ar", t) for k, t in maryam], 20)
for book in ["animals", "home", "plants", "phrases", "ramadan"]:
    its = items(book)
    chunked(f"{book}_ar", [(i, "ar", a) for i, a, e in its])
    chunked(f"{book}_en", [(i, "en", e) for i, a, e in its])
chunked("letters_ar", [(f"letter_ar_{n+1:02d}", "ar", f"{nm}. {ch}. {w}") for n, (ch, nm, w) in enumerate(letters_ar)], 14)
chunked("letters_en", [(f"letter_en_{n+1:02d}", "en", f"{ch}. {ch} is for {w}") for n, (ch, nm, w) in enumerate(letters_en)], 13)
chunked("numbers_ar", [(f"num_{n}", "ar", ar_nums[n]) for n in range(1, 21)], 20)
chunked("numbers_en", [(f"num_{n}", "en", en_nums[n]) for n in range(1, 21)], 20)
chunked("manners", [(f"manner_q_{i}", "ar", q) for i, (q, s) in enumerate(manners)] + [(f"manner_say_{i}", "ar", s) for i, (q, s) in enumerate(manners)], 13)
for sid, title, pages, qs, lesson, iraqi in stories:
    ent = [(f"story_{sid}_{p}", "ar", t) for p, t in enumerate(pages)] + [(f"storyq_{sid}_{q}", "ar", t) for q, t in enumerate(qs)]
    if sid not in ("moon", "star"): ent.append((f"story_end_{sid}", "ar", f"{'خلصت الحكاية' if iraqi else 'انتهت القصة'}! تعلّمنا {lesson}"))
    chunked(f"story_{sid}", ent, 20)

# the reading path (content/Reading.kt): prompts, sentences and little stories, all with harakat
reading = re.findall(r'Line\("(read_\w+)", "\w*", "([^"]+)"\)', open(SRC + "Reading.kt", encoding="utf-8").read())
chunked("reading", [(k, "ar", t) for k, t in reading], 20)

# the new corners (content/Family.kt): بيت العمّة، مشاعري، رمضان والعيد
family = re.findall(r'P\("(\w+)", "(ar|en)", "([^"]+)"\)', open(SRC + "Family.kt", encoding="utf-8").read())
chunked("family", [(k, l, t) for k, l, t in family], 20)

# روضة مريم (content/Kinder.kt)
kinder = re.findall(r'P\("(\w+)", "(ar|en)", "([^"]+)"\)', open(SRC + "Kinder.kt", encoding="utf-8").read())
chunked("kinder", [(k, l, t) for k, l, t in kinder], 20)

# sentence pieces the app joins (questions, sums, letter names...). Added last: existing recordings win.
chunked("pieces_ar", [(k, l, t) for k, l, t in parts if l == "ar"], 25)
chunked("pieces_en", [(k, l, t) for k, l, t in parts if l == "en"], 25)
# the names of the games and areas (content/Labels.kt), read by the 🔊 on every tile
labels = re.findall(r'P\("(\w+)", "(ar|en)", "([^"]+)"\)', open(SRC + "Labels.kt", encoding="utf-8").read())
chunked("labels", [(k, l, t) for k, l, t in labels if l == "ar"], 24)
chunked("labels_en", [(k, l, t) for k, l, t in labels if l == "en"], 24)
chunked("letter_names_ar", [(f"lname_ar_{n+1:02d}", "ar", nm) for n, (ch, nm, w) in enumerate(letters_ar)], 28)
chunked("letter_words_ar", [(f"lword_ar_{n+1:02d}", "ar", w) for n, (ch, nm, w) in enumerate(letters_ar)], 28)
chunked("letter_chars_en", [(f"lchar_en_{n+1:02d}", "en", ch) for n, (ch, nm, w) in enumerate(letters_en)], 26)
chunked("letter_words_en", [(f"lword_en_{n+1:02d}", "en", w) for n, (ch, nm, w) in enumerate(letters_en)], 26)
# letter sounds with harakat: syl_ar_<letter 00-27>_<a|i|u> (the order of Content.arLetters)
F, K, D = "\u064e", "\u0650", "\u064f"
syl = []
for n, (ch, nm, w) in enumerate(letters_ar):
    for code, mark in (("a", F), ("i", K), ("u", D)):
        syl.append((f"syl_ar_{n:02d}_{code}", "ar", ("إ" if ch == "أ" and code == "i" else ch) + mark))
chunked("letter_sounds_ar", syl, 15)

# phrases share text with maryam lines ("تصبحون على خير"): first key wins in the app, keep the same here
seen, out = set(), []
for r in rows:
    if (r[2], r[3]) in seen: continue
    seen.add((r[2], r[3])); out.append(r)
rows = out

os.makedirs("design/audio", exist_ok=True)
with open("design/audio/manifest.tsv", "w", encoding="utf-8") as f:
    f.write("batch\tkey\tlang\ttext\n")
    for r in rows: f.write("\t".join(r) + "\n")

titles = {"maryam": "جمل مريم (تشجيع وأسئلة)", "animals": "الحيوانات", "home": "أشياء حولنا", "plants": "النباتات والألوان",
          "phrases": "كلمات جميلة", "letters": "الحروف", "numbers": "الأرقام", "manners": "الآداب", "story": "قصة"}
order = []
for r in rows:
    if r[0] not in order: order.append(r[0])
md = ["# تسجيلات عالم مريم – قائمة القراءة", "",
      f"مجموع التسجيلات: **{len(rows)}** في **{len(order)}** دفعة. ابدأ من الأعلى: الأهم أولاً.", "",
      "## طريقة التسجيل (من الهاتف)",
      "1. افتح مسجّل الصوت في هاتفك، في غرفة هادئة، والهاتف على بُعد شبر من فمك.",
      "2. اقرأ دفعة واحدة كاملة بالترتيب، بصوت واضح ومرح وبطيء قليلاً، واسكت **ثانيتين** بين كل سطر والذي بعده.",
      "3. لا تقرأ الأرقام ولا أسماء الملفات، اقرأ النص فقط. إذا أخطأت: اسكت ثانيتين وأعد السطر نفسه، ثم أكمل.",
      "4. أرسل التسجيل هنا واكتب اسم الدفعة، مثل: «تسجيل animals_ar_1».",
      "", "صوت مولّد بالذكاء الاصطناعي يصلح أيضاً: ولّد كل دفعة كملف واحد بنفس الترتيب مع سكتة بين الأسطر.", "",
      "**الأصوات الحالية في التطبيق (النسخة النهائية):** إيليفن لابز، نموذج eleven_v4 — العربي بصوت «لين» والإنجليزي بصوت «لايرا». قُطّعت بالأداة tools/cut_by_times.py حسب توقيت الكلمات.", ""]
for b in order:
    lst = [r for r in rows if r[0] == b]
    base = b.split("_")[0]; lang = "English" if lst[0][2] == "en" else "عربي"
    md += [f"### `{b}` — {titles.get(base, base)} ({lang}، {len(lst)} سطر)", ""]
    md += [f"{n}. {r[3]}" for n, r in enumerate(lst, 1)] + [""]
open("design/audio/README.md", "w", encoding="utf-8").write("\n".join(md))
print(len(rows), "recordings in", len(order), "batches")
