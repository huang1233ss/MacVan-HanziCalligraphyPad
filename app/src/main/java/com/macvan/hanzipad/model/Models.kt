package com.macvan.hanzipad.model

import kotlinx.serialization.Serializable
import java.util.UUID

enum class CalligraphyFont(
    val id: String,
    val displayName: String,
    val chineseName: String,
    val assetFileName: String,
    val samplePreview: String
) {
    WENKAI_KAITI(
        id = "wenkai_kaiti",
        displayName = "Văn Khải (Khải Thư)",
        chineseName = "霞鹜文楷",
        assetFileName = "wenkai_kaiti.ttf",
        samplePreview = "永和九年"
    ),
    MASHANZHENG_BRUSH(
        id = "mashanzheng_brush",
        displayName = "Mã Thiện Chính (Bút Lông)",
        chineseName = "马善政楷书",
        assetFileName = "mashanzheng_brush.ttf",
        samplePreview = "山高水长"
    ),
    ZHIMANGXING_XINGSHU(
        id = "zhimangxing_xingshu",
        displayName = "Chí Mãng (Hành Thư)",
        chineseName = "志莽行书",
        assetFileName = "zhimangxing_xingshu.ttf",
        samplePreview = "行云流水"
    ),
    LIUJIAN_CAOSHU(
        id = "liujian_caoshu",
        displayName = "Lưu Giang (Thảo Thư)",
        chineseName = "流江毛草",
        assetFileName = "liujian_caoshu.ttf",
        samplePreview = "龙飞凤舞"
    ),
    LONGCANG_XINGKAI(
        id = "longcang_xingkai",
        displayName = "Long Tàng (Hành Khải)",
        chineseName = "龙藏体",
        assetFileName = "longcang_xingkai.ttf",
        samplePreview = "清风明月"
    ),
    XIAOWEI_SONGTI(
        id = "xiaowei_songti",
        displayName = "Tiểu Vi (Tống Thể)",
        chineseName = "小薇宋体",
        assetFileName = "xiaowei_songti.ttf",
        samplePreview = "文质彬彬"
    );

    companion object {
        fun fromId(id: String): CalligraphyFont =
            entries.firstOrNull { it.id == id } ?: WENKAI_KAITI
    }
}

@Serializable
enum class GridStyle(val label: String, val chineseLabel: String) {
    MI_ZI_GE("Ô Mễ", "米字格"),
    TIAN_ZI_GE("Ô Điền", "田字格"),
    HUI_GONG_GE("Hồi Cung", "回宫格"),
    JIU_GONG_GE("Cửu Cung", "九宫格"),
    BLANK("Trống", "空白")
}

@Serializable
enum class PaperTheme(
    val label: String,
    val backgroundArgb: Long,
    val gridLineArgb: Long,
    val gridGuideArgb: Long,
    val defaultInkArgb: Long
) {
    XUAN_WARM("Giấy Tuyên", 0xFFFAF5E8, 0xFFB8423A, 0xFFD9958E, 0xFF1C1917),
    AGED_SCROLL("Cổ Thư", 0xFFF1E4CA, 0xFFA23E32, 0xFFC98B7C, 0xFF2A1C11),
    PURE_WHITE("Trắng Sáng", 0xFFFFFFFF, 0xFFCC4444, 0xFFE5A0A0, 0xFF111111),
    BAMBOO_GREEN("Trúc Thanh", 0xFFEEF4EB, 0xFF47825E, 0xFF9AC2A7, 0xFF19281E),
    INK_DARK("Ban Đêm", 0xFF1E1E22, 0xFF8C4646, 0xFF5A3333, 0xFFEBE4D6)
}

enum class EditorMode(val label: String) {
    HANDWRITE("Viết tay"),
    TYPE("Gõ chữ"),
    ERASE("Tẩy")
}

@Serializable
enum class BrushType(val label: String, val chineseLabel: String) {
    CALLIGRAPHY_BRUSH("Bút lông", "毛笔"),
    FOUNTAIN_PEN("Bút máy", "钢笔"),
    PENCIL("Bút chì", "铅笔"),
    HIGHLIGHTER("Bút nhớ", "荧光")
}

@Serializable
enum class TextAlignMode(val label: String) {
    LEFT("Trái"),
    CENTER("Giữa"),
    RIGHT("Phải")
}

@Serializable
data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 0.5f
)

@Serializable
data class InkStroke(
    val id: String = UUID.randomUUID().toString(),
    val points: List<StrokePoint>,
    val colorArgb: Long = 0xFF1C1917,
    val baseWidthRatio: Float = 0.012f,
    val brushType: BrushType = BrushType.CALLIGRAPHY_BRUSH
)

@Serializable
data class PageDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val text: String = "",
    val fontId: String = CalligraphyFont.WENKAI_KAITI.id,
    val textScale: Float = 0.78f,
    val textColorArgb: Long = 0xFF1C1917,
    val textOpacity: Float = 1.0f,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val textAlign: TextAlignMode = TextAlignMode.LEFT,
    val columns: Int = 8,
    val rows: Int = 10,
    val gridStyle: GridStyle = GridStyle.MI_ZI_GE,
    val paperTheme: PaperTheme = PaperTheme.XUAN_WARM,
    val strokes: List<InkStroke> = emptyList()
)

@Serializable
data class Notebook(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "Luyện chữ",
    val coverColorArgb: Long = 0xFF9E2A2B,
    val isPinned: Boolean = false,
    val defaultFontId: String = CalligraphyFont.WENKAI_KAITI.id,
    val defaultGridStyle: GridStyle = GridStyle.MI_ZI_GE,
    val defaultPaperTheme: PaperTheme = PaperTheme.XUAN_WARM,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val pages: List<PageDocument> = listOf(PageDocument())
)

object NotebookPalette {
    val coverColors: List<Pair<String, Long>> = listOf(
        "Chu Sa" to 0xFF9E2A2B,
        "Thanh Hoa" to 0xFF2B4C7E,
        "Trúc Diệp" to 0xFF2F5D50,
        "Mặc Ngọc" to 0xFF2C2C34,
        "Hổ Phách" to 0xFF9A6324,
        "Tử Đàn" to 0xFF5D3A58
    )

    val inkColors: List<Pair<String, Long>> = listOf(
        "Mực đen" to 0xFF1C1917,
        "Đỏ son" to 0xFFB82925,
        "Xanh lam" to 0xFF1E4E8C,
        "Xanh trúc" to 0xFF215E42,
        "Nâu cổ" to 0xFF6B4226,
        "Mực trắng" to 0xFFEBE4D6
    )

    val categories: List<String> = listOf(
        "Luyện chữ",
        "Từ vựng",
        "Thơ văn",
        "Ghi chép"
    )

    val practiceTemplates: List<Pair<String, String>> = listOf(
        "Vĩnh Tự Bát Pháp (永字八法)" to "永永永永永永永永\n侧勒努趯策掠啄磔\n天地玄黄宇宙洪荒\n日月盈昃辰宿列张",
        "Tĩnh Dạ Tư (静夜思 · Lý Bạch)" to "静夜思\n床前明月光\n疑是地上霜\n举头望明月\n低头思故乡",
        "Xuân Hiểu (春晓 · Mạnh Hạo Nhiên)" to "春晓\n春眠不觉晓\n处处闻啼鸟\n夜来风雨声\n花落知多少",
        "Luyện HSK Cơ Bản" to "你好谢谢再见对不起\n学习汉字书法练习本\n春花秋月高山流水\n宁静致远厚德载物"
    )
}
