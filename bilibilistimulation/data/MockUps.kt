package com.example.bilibilistimulation.data

/**
 * 本地假数据。
 *
 * 图片/视频全部来自 app/src/main/assets/drawable/<UP 名>/ 目录：
 * - 头像.jpg 或 头像_<时间戳>.jpg 是头像
 * - 动态N*.jpg 属于同一条动态（九宫格）
 * - 动态N.mp4 是一条视频动态
 *
 * 文案与日期：有 txt 的 UP 主严格按 txt 内容；没有 txt 的 UP 主无文案，
 * 日期在 2026 年 1-10 月内随机，且序号越小（越新发布）日期越新。
 */
object MockUps {

    private fun asset(dir: String, file: String) = "drawable/$dir/$file"

    private fun photoMoment(
        id: String,
        text: String,
        date: String,
        likes: Int,
        comments: Int,
        shares: Int,
        dir: String,
        images: List<String>
    ) = Moment(
        id = id,
        text = text,
        date = date,
        likes = likes,
        comments = comments,
        shares = shares,
        images = images.map { asset(dir, it) }
    )

    private fun videoMoment(
        id: String,
        text: String,
        date: String,
        likes: Int,
        comments: Int,
        shares: Int,
        dir: String,
        file: String
    ) = Moment(
        id = id,
        text = text,
        date = date,
        likes = likes,
        comments = comments,
        shares = shares,
        video = asset(dir, file)
    )

    private val lindsey = Up(
        id = "lindsey_7",
        name = "lindsey_7",
        avatar = asset("lindsey_7", "头像.jpg"),
        fans = 5_200_000L,
        uid = 20541267L,
        moments = listOf(
            photoMoment(
                id = "lindsey_m1",
                text = "不知不觉又过了一个秋",
                date = "2026-11-26",
                likes = 352000, comments = 5600, shares = 3800,
                dir = "lindsey_7",
                images = listOf("动态1a.jpg", "动态1b.jpg", "动态1v.jpg", "动态1y.jpg")
            ),
            photoMoment(
                id = "lindsey_m2",
                text = "如果人人都懂耄耋，那耄耋也太普通了",
                date = "2026-10-29",
                likes = 318000, comments = 4300, shares = 2600,
                dir = "lindsey_7",
                images = listOf("动态2a.jpg", "动态2b.jpg", "动态2c.jpg")
            ),
            photoMoment(
                id = "lindsey_m3",
                text = "飛過一片時間海。",
                date = "2026-08-08",
                likes = 267000, comments = 3100, shares = 1900,
                dir = "lindsey_7",
                images = listOf("动态3a.jpg", "动态3b.jpg", "动态3k.jpg", "动态3t.jpg")
            ),
            videoMoment(
                id = "lindsey_m4",
                text = "",
                date = "2026-05-17",
                likes = 214000, comments = 2400, shares = 1200,
                dir = "lindsey_7",
                file = "动态4.mp4"
            )
        )
    )

    private val yibei = Up(
        id = "yibeijiuhe",
        name = "一杯酒禾",
        avatar = asset("一杯酒禾", "头像.jpg"),
        fans = 3_120_000L,
        uid = 18392041L,
        moments = listOf(
            videoMoment(
                id = "yibei_m1",
                text = "啊啊这条起高了原本想重新录的，今天状态不对发个库存吧",
                date = "2026-08-07",
                likes = 208000, comments = 3200, shares = 2100,
                dir = "一杯酒禾",
                file = "动态1.mp4"
            ),
            videoMoment(
                id = "yibei_m2",
                text = "今天外面很凉快，在室外录个练歌，雨停后27度的室外微风拂拂，偶尔飘点小雨点，舒服~",
                date = "2026-07-20",
                likes = 176000, comments = 2600, shares = 1600,
                dir = "一杯酒禾",
                file = "动态2.mp4"
            ),
            videoMoment(
                id = "yibei_m3",
                text = "今天睡醒时脑子里是这首！依旧一分钟长视频！",
                date = "2026-07-17",
                likes = 143000, comments = 1900, shares = 1100,
                dir = "一杯酒禾",
                file = "动态3.mp4"
            )
        )
    )

    private val qianci = Up(
        id = "qianci",
        name = "前刺",
        avatar = asset("前刺", "头像_2026-11-27-15-32-03-77_2332cb9b27b851.jpg"),
        fans = 4_860_000L,
        uid = 33728105L,
        moments = listOf(
            videoMoment(
                id = "qianci_m1", text = "", date = "2026-10-21",
                likes = 246000, comments = 3600, shares = 2400,
                dir = "前刺", file = "动态1.mp4"
            ),
            videoMoment(
                id = "qianci_m2", text = "", date = "2026-09-14",
                likes = 219000, comments = 2900, shares = 1800,
                dir = "前刺", file = "动态2.mp4"
            ),
            videoMoment(
                id = "qianci_m3", text = "", date = "2026-07-02",
                likes = 187000, comments = 2200, shares = 1300,
                dir = "前刺", file = "动态3.mp4"
            )
        )
    )

    private val xiyue = Up(
        id = "xiyue",
        name = "熙悦",
        avatar = asset("熙悦", "头像_2026-11-27_144128_770.jpg"),
        fans = 6_580_000L,
        uid = 51203774L,
        moments = listOf(
            videoMoment(
                id = "xiyue_m1",
                text = "什么你的我的吖，​连你也是我的呀.",
                date = "2026-10-12",
                likes = 462000, comments = 6800, shares = 4100,
                dir = "熙悦",
                file = "动态1_2026-11-27_144357_860.mp4"
            ),
            photoMoment(
                id = "xiyue_m2",
                text = "这么会准备惊喜宠女朋友的男朋友到底是谁家的啊！！（我家的 ୧⍢⃝୨）哈哈哈哈哈哈哈~~~ʱªʱªʱª (ᕑᗢᓫ∗)˒.",
                date = "2026-09-25",
                likes = 418000, comments = 5400, shares = 3200,
                dir = "熙悦",
                images = listOf("动态2_2026-11-27_144526_210.jpg")
            ),
            photoMoment(
                id = "xiyue_m3",
                text = "📍ě𝐢 𝐦é𝐧𝐠 \n\n​    “当幸福来敲门，请你开厦门.”",
                date = "2026-09-03",
                likes = 386000, comments = 7900, shares = 4800,
                dir = "熙悦",
                images = listOf(
                    "动态3_2026-11-27_144612_592.jpg",
                    "动态3_2026-11-27_144620_801.jpg",
                    "动态3_2026-11-27_144627_329.jpg",
                    "动态3_2026-11-27_144634_606.jpg",
                    "动态3_2026-11-27_144641_061.jpg",
                    "动态3_2026-11-27_144648_114.jpg",
                    "动态3_2026-11-27_144654_029.jpg",
                    "动态3_2026-11-27_144659_940.jpg",
                    "动态3_2026-11-27_144706_732.jpg"
                )
            )
        )
    )

    private val meigui = Up(
        id = "meigui",
        name = "玫瑰开遍山野",
        avatar = asset("玫瑰开遍山野", "头像_2026-11-27_142932_781.jpg"),
        fans = 9_030_000L,
        uid = 29018354L,
        moments = listOf(
            photoMoment(
                id = "meigui_m1",
                text = "海岛日记🏝️",
                date = "2026-09-06",
                likes = 592000, comments = 8400, shares = 5200,
                dir = "玫瑰开遍山野",
                images = listOf(
                    "动态1_2026-11-27_143159_375.jpg",
                    "动态1_2026-11-27_143213_508.jpg",
                    "动态1_2026-11-27_143228_737.jpg",
                    "动态1_2026-11-27_143237_424.jpg",
                    "动态1_2026-11-27_143249_480.jpg",
                    "动态1_2026-11-27_143308_833.jpg",
                    "动态1_2026-11-27_143315_428.jpg",
                    "动态1_2026-11-27_143330_507.jpg",
                    "动态1_2026-11-27_143337_646.jpg"
                )
            ),
            photoMoment(
                id = "meigui_m2",
                text = "𝐈𝐭'𝐬 𝐦𝐲 𝐛𝐢𝐫𝐭𝐡𝐝𝐚𝐲. 🎂",
                date = "2026-09-04",
                likes = 538000, comments = 9600, shares = 4800,
                dir = "玫瑰开遍山野",
                images = listOf(
                    "动态2_2026-11-27_143406_622.jpg",
                    "动态2_2026-11-27_143415_961.jpg",
                    "动态2_2026-11-27_143424_966.jpg",
                    "动态2_2026-11-27_143432_595.jpg",
                    "动态2_2026-11-27_143439_246.jpg",
                    "动态2_2026-11-27_143446_506.jpg",
                    "动态2_2026-11-27_143454_466.jpg",
                    "动态2_2026-11-27_143510_355.jpg",
                    "动态2_2026-11-27_143524_483.jpg"
                )
            ),
            photoMoment(
                id = "meigui_m3",
                text = "“ 祝来年春山昂首 ，我为己筹谋，不再自否”",
                date = "2025-12-31",
                likes = 473000, comments = 6300, shares = 3100,
                dir = "玫瑰开遍山野",
                images = listOf(
                    "动态3_2026-11-27_143850_201.jpg",
                    "动态3_2026-11-27_143908_135.jpg",
                    "动态3_2026-11-27_143916_559.jpg",
                    "动态3_2026-11-27_143923_580.jpg",
                    "动态3_2026-11-27_143930_241.jpg",
                    "动态3_2026-11-27_143937_296.jpg"
                )
            )
        )
    )

    private val wawa = Up(
        id = "wawa",
        name = "瓦瓦",
        avatar = asset("瓦瓦", "头像.jpg"),
        fans = 20_000_000L,
        uid = 47562019L,
        moments = listOf(
            videoMoment(
                id = "wawa_m1", text = "", date = "2026-09-30",
                likes = 1257000, comments = 18600, shares = 12400,
                dir = "瓦瓦", file = "动态1.mp4"
            ),
            videoMoment(
                id = "wawa_m2", text = "", date = "2026-08-11",
                likes = 1083000, comments = 12400, shares = 8600,
                dir = "瓦瓦", file = "动态2.mp4"
            )
        )
    )

    private val shiyu = Up(
        id = "shiyu",
        name = "诗予",
        avatar = asset("诗予", "头像_2026-11-27_144959_258.jpg"),
        fans = 2_750_000L,
        uid = 16830274L,
        moments = listOf(
            photoMoment(
                id = "shiyu_m1", text = "什么OAO", date = "2026-11-01",
                likes = 168000, comments = 2700, shares = 1600,
                dir = "诗予", images = listOf("动态1_2026-11-27_144942_996.jpg")
            ),
            photoMoment(
                id = "shiyu_m2", text = "所有人感受", date = "2026-07-06",
                likes = 137000, comments = 1900, shares = 1100,
                dir = "诗予", images = listOf("动态2_2026-11-27_145108_160.jpg")
            ),
            photoMoment(
                id = "shiyu_m3", text = "我已力竭", date = "2026-04-04",
                likes = 124000, comments = 1400, shares = 800,
                dir = "诗予", images = listOf("动态3_2026-11-27_145319_501.jpg")
            ),
            photoMoment(
                id = "shiyu_m4", text = "每周一更武理取闹", date = "2026-03-18",
                likes = 108000, comments = 1100, shares = 600,
                dir = "诗予", images = listOf("动态4_2026-11-27_145357_370.jpg")
            )
        )
    )

    private val yanhao = Up(
        id = "yanhao",
        name = "闫浩",
        avatar = asset("闫浩", "头像.jpg"),
        fans = 14_000_000L,
        uid = 62930185L,
        moments = listOf(
            videoMoment(
                id = "yanhao_m1", text = "", date = "2026-10-08",
                likes = 842000, comments = 11200, shares = 7400,
                dir = "闫浩", file = "动态1.mp4"
            ),
            videoMoment(
                id = "yanhao_m2", text = "", date = "2026-07-19",
                likes = 764000, comments = 9300, shares = 5800,
                dir = "闫浩", file = "动态2.mp4"
            ),
            videoMoment(
                id = "yanhao_m3", text = "", date = "2026-04-03",
                likes = 651000, comments = 7100, shares = 4200,
                dir = "闫浩", file = "动态3.mp4"
            )
        )
    )

    /** 顶部横向关注列表的显示顺序 */
    val ups: List<Up> = listOf(lindsey, yibei, qianci, xiyue, meigui, wawa, shiyu, yanhao)
}
