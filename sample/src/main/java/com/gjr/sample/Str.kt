package com.gjr.sample

import android.content.Context

/**
 * 八语文案表：English（默认）/ 简体中文 / Русский / Français / Deutsch / Español / Português / हिन्दी。
 * 全部写在代码里，切换语言后重建 Activity 立即生效。
 */
object Str {

    /** 语言数量，切换按钮按这个取模。 */
    const val COUNT = 8

    private val M = HashMap<String, Array<String>>()

    private fun p(
        key: String,
        en: String,
        zh: String,
        ru: String,
        fr: String,
        de: String,
        es: String,
        pt: String,
        hi: String,
    ) {
        M[key] = arrayOf(en, zh, ru, fr, de, es, pt, hi)
    }

    init {
        p("on", "On", "开", "Вкл", "Activé", "An", "Activado", "Ativado", "चालू")
        p("off", "Off", "关", "Выкл", "Désactivé", "Aus", "Desactivado", "Desativado", "बंद")

        p("nav1", "Tab 1", "导航一", "Вкладка 1", "Onglet 1", "Tab 1", "Pestaña 1", "Aba 1", "टैब 1")
        p("nav2", "Tab 2", "导航二", "Вкладка 2", "Onglet 2", "Tab 2", "Pestaña 2", "Aba 2", "टैब 2")
        p("nav3", "Tab 3", "导航三", "Вкладка 3", "Onglet 3", "Tab 3", "Pestaña 3", "Aba 3", "टैब 3")
        p("nav4", "Tab 4", "导航四", "Вкладка 4", "Onglet 4", "Tab 4", "Pestaña 4", "Aba 4", "टैब 4")
        p("nav5", "Tab 5", "导航五", "Вкладка 5", "Onglet 5", "Tab 5", "Pestaña 5", "Aba 5", "टैब 5")
        p("nav6", "Tab 6", "导航六", "Вкладка 6", "Onglet 6", "Tab 6", "Pestaña 6", "Aba 6", "टैब 6")
        p("nav7", "Tab 7", "导航七", "Вкладка 7", "Onglet 7", "Tab 7", "Pestaña 7", "Aba 7", "टैब 7")
        p("nav8", "Tab 8", "导航八", "Вкладка 8", "Onglet 8", "Tab 8", "Pestaña 8", "Aba 8", "टैब 8")

        // 8 项以上用数字模板，避免为每个数量都写一条文案
        p("navN", "Tab %d", "导航 %d", "Вкладка %d", "Onglet %d", "Tab %d", "Pestaña %d", "Aba %d", "टैब %d")

        p("more", "More", "更多", "Ещё", "Plus", "Mehr", "Más", "Mais", "और")
        p("more_title", "More options", "更多选项", "Ещё варианты", "Plus d’options", "Weitere Optionen", "Más opciones", "Mais opções", "और विकल्प")

        p("tabs", "Tabs", "导航项数量", "Вкладки", "Onglets", "Tabs", "Pestañas", "Abas", "टैब")

        p("sw1", "Switch 1", "开关一", "Переключатель 1", "Commutateur 1", "Schalter 1", "Interruptor 1", "Interruptor 1", "स्विच 1")
        p("sw2", "Switch 2", "开关二", "Переключатель 2", "Commutateur 2", "Schalter 2", "Interruptor 2", "Interruptor 2", "स्विच 2")
        p("sw3", "Switch 3", "开关三", "Переключатель 3", "Commutateur 3", "Schalter 3", "Interruptor 3", "Interruptor 3", "स्विच 3")

        p(
            "opt4",
            "Option 4: 5-choice dialog",
            "选项四：五选项弹窗",
            "Опция 4: диалог с 5 вариантами",
            "Option 4 : dialogue à 5 choix",
            "Option 4: Dialog mit 5 Optionen",
            "Opción 4: diálogo de 5 opciones",
            "Opção 4: diálogo com 5 opções",
            "विकल्प 4: 5-विकल्प संवाद",
        )
        p("dlg_title", "Choose an option", "请选择一个选项", "Выберите вариант", "Choisissez une option", "Option wählen", "Elige una opción", "Escolha uma opção", "एक विकल्प चुनें")
        p("opt1", "Choice 1", "选项一", "Вариант 1", "Choix 1", "Option 1", "Opción 1", "Opção 1", "विकल्प 1")
        p("opt2", "Choice 2", "选项二", "Вариант 2", "Choix 2", "Option 2", "Opción 2", "Opção 2", "विकल्प 2")
        p("opt3", "Choice 3", "选项三", "Вариант 3", "Choix 3", "Option 3", "Opción 3", "Opção 3", "विकल्प 3")
        p("opt4i", "Choice 4", "选项四", "Вариант 4", "Choix 4", "Option 4", "Opción 4", "Opção 4", "विकल्प 4")
        p("opt5i", "Choice 5", "选项五", "Вариант 5", "Choix 5", "Option 5", "Opción 5", "Opção 5", "विकल्प 5")

        p(
            "open_second",
            "Open full-screen page",
            "打开全屏二级界面",
            "Открыть полноэкранную страницу",
            "Ouvrir la page plein écran",
            "Vollbildseite öffnen",
            "Abrir página a pantalla completa",
            "Abrir página em tela cheia",
            "पूर्ण-स्क्रीन पेज खोलें",
        )
        p("lang", "Language: ", "切换语言：", "Язык: ", "Langue : ", "Sprache: ", "Idioma: ", "Idioma: ", "भाषा: ")
        p("langname", "English", "简体中文", "Русский", "Français", "Deutsch", "Español", "Português", "हिन्दी")

        p("opt7", "Option 7: Radio group", "选项七：互斥单选", "Опция 7: группа радио", "Option 7 : boutons radio", "Option 7: Radiogruppe", "Opción 7: grupo de opciones", "Opção 7: grupo de opções", "विकल्प 7: रेडियो समूह")
        p("radio1", "Radio A", "单选项一", "Вариант A", "Option A", "Option A", "Opción A", "Opção A", "विकल्प A")
        p("radio2", "Radio B", "单选项二", "Вариант B", "Option B", "Option B", "Opción B", "Opção B", "विकल्प B")
        p("radio3", "Radio C", "单选项三", "Вариант C", "Option C", "Option C", "Opción C", "Opção C", "विकल्प C")

        p("opt8", "Option 8: Opacity (0-100)", "选项八：透明度滑杆（0-100）", "Опция 8: прозрачность (0–100)", "Option 8 : opacité (0-100)", "Option 8: Deckkraft (0-100)", "Opción 8: opacidad (0-100)", "Opção 8: opacidade (0-100)", "विकल्प 8: अपारदर्शिता (0-100)")
        p("opacity_now", "Opacity: ", "当前透明度：", "Прозрачность: ", "Opacité : ", "Deckkraft: ", "Opacidad: ", "Opacidade: ", "अपारदर्शिता: ")
        p("opacity_preview", "Opacity preview", "透明度预览", "Предпросмотр", "Aperçu de l’opacité", "Vorschau", "Vista previa", "Pré-visualização", "पूर्वावलोकन")

        p("opt9", "Option 9: Enter text", "选项九：点击输入文本", "Опция 9: ввод текста", "Option 9 : saisir du texte", "Option 9: Text eingeben", "Opción 9: introducir texto", "Opção 9: inserir texto", "विकल्प 9: टेक्स्ट दर्ज करें")
        p("input_title", "Enter text", "请输入文本", "Введите текст", "Saisir un texte", "Text eingeben", "Introduce texto", "Insira um texto", "टेक्स्ट दर्ज करें")
        p("input_hint", "Text to show", "输入要显示的文本", "Текст для показа", "Texte à afficher", "Anzuzeigender Text", "Texto a mostrar", "Texto a exibir", "दिखाने के लिए टेक्स्ट")
        p("tap_input", "Tap to enter text", "点击输入文本", "Нажмите, чтобы ввести", "Appuyer pour saisir", "Zum Eingeben tippen", "Toca para escribir", "Toque para inserir", "टेक्स्ट दर्ज करने के लिए टैप करें")
        p("cancel", "Cancel", "取消", "Отмена", "Annuler", "Abbrechen", "Cancelar", "Cancelar", "रद्द करें")
        p("ok", "OK", "确认", "ОК", "OK", "OK", "OK", "OK", "ठीक है")

        p("opt10", "Option 10: Color picker", "选项十：颜色选择器", "Опция 10: выбор цвета", "Option 10 : sélecteur de couleur", "Option 10: Farbauswahl", "Opción 10: selector de color", "Opção 10: seletor de cor", "विकल्प 10: रंग चयनकर्ता")

        p("version", "Version: ", "当前版本：", "Версия: ", "Version : ", "Version: ", "Versión: ", "Versão: ", "संस्करण: ")
        p("check", "Check for updates", "检查更新", "Проверить обновления", "Vérifier les mises à jour", "Nach Updates suchen", "Buscar actualizaciones", "Verificar atualizações", "अपडेट जाँचें")
        p("latest", "Already up to date", "已是最新版本", "Установлена последняя версия", "Déjà à jour", "Bereits aktuell", "Ya está actualizado", "Já está atualizado", "पहले से अद्यतित")

        p("desc_prefix", "Description ", "说明 ", "Описание ", "Description ", "Beschreibung ", "Descripción ", "Descrição ", "विवरण ")
        p("sw_prefix", "Switch ", "开关 ", "Переключатель ", "Commutateur ", "Schalter ", "Interruptor ", "Interruptor ", "स्विच ")
        p("row_on", "On", "开", "Вкл", "Activé", "An", "Activado", "Ativado", "चालू")

        p("second_title", "Full-screen Page", "全屏二级界面", "Полноэкранная страница", "Page plein écran", "Vollbildseite", "Página a pantalla completa", "Página em tela cheia", "पूर्ण-स्क्रीन पेज")
        p("second_sub", "Choose one of the three options:", "请从下面三个选项中选择一个：", "Выберите один из трёх вариантов:", "Choisissez l’une des trois options :", "Wähle eine der drei Optionen:", "Elige una de las tres opciones:", "Escolha uma das três opções:", "तीन में से एक विकल्प चुनें:")
        p("back", "Back", "返回", "Назад", "Retour", "Zurück", "Volver", "Voltar", "वापस")

        // 悬浮测试面板（外挂）
        p("panel_title", "UI test", "界面测试", "Тест UI", "Test UI", "UI-Test", "Prueba de UI", "Teste de UI", "UI परीक्षण")
        p("panel_hint", "Drag the title or ball to move; tap the ball to collapse", "拖动标题或圆球可移动，点圆球收起", "Тяните заголовок или шарик; нажмите на шарик, чтобы свернуть", "Faites glisser le titre ou la boule ; touchez la boule pour réduire", "Titel oder Kugel ziehen; Kugel antippen zum Einklappen", "Arrastra el título o la bola; toca la bola para plegar", "Arraste o título ou a bola; toque na bola para recolher", "शीर्षक या गेंद खींचें; गेंद दबाकर समेटें")
        p("ball", "UI", "测", "UI", "UI", "UI", "UI", "UI", "UI")
        p("badge", "Badge", "徽标", "Значок", "Badge", "Badge", "Insignia", "Selo", "बैज")
        p("position", "Position", "位置", "Позиция", "Position", "Position", "Posición", "Posição", "स्थान")
        p("show_all", "Show all", "全部显示", "Показать все", "Tout afficher", "Alle anzeigen", "Mostrar todo", "Mostrar tudo", "सभी दिखाएँ")
        p("count", "Count", "数字", "Число", "Nombre", "Zahl", "Número", "Número", "संख्या")
        p("input", "Input", "输入", "Ввод", "Saisir", "Eingabe", "Entrada", "Entrada", "इनपुट")
        p("tabs_short", "Tabs", "导航项", "Вкладки", "Onglets", "Tabs", "Pestañas", "Abas", "टैब")
        p("haptic", "Haptic", "触觉", "Вибрация", "Vibration", "Haptik", "Háptico", "Tátil", "स्पर्श")
        p("badge_none", "None", "无", "Нет", "Aucun", "Keiner", "Ninguna", "Nenhum", "कोई नहीं")
        p("badge_dot", "Dot", "红点", "Точка", "Point", "Punkt", "Punto", "Ponto", "बिंदु")
        p("badge_count", "Count", "数字", "Число", "Nombre", "Zahl", "Número", "Número", "संख्या")
        p("badge_text", "Text", "文本", "Текст", "Texte", "Text", "Texto", "Texto", "पाठ")
        p("input_title", "Badge count", "输入角标数字", "Число на значке", "Nombre du badge", "Badge-Zahl", "Número de la insignia", "Número do selo", "बैज संख्या")
        p("light", "Light", "浅色", "Светлая", "Clair", "Hell", "Claro", "Claro", "हल्का")
        p("rtl", "RTL preview", "RTL 预览", "Предпросмотр RTL", "Aperçu RTL", "RTL-Vorschau", "Vista previa RTL", "Prévia RTL", "RTL पूर्वावलोकन")
        p("family", "Components", "组件", "Компоненты", "Composants", "Komponenten", "Componentes", "Componentes", "घटक")
        p("card_title", "Card", "卡片", "Карточка", "Carte", "Karte", "Tarjeta", "Cartão", "कार्ड")
        p("card_body", "Glass surface for grouping content", "用于承载分组内容的玻璃底板", "Стеклянная подложка для группировки", "Surface en verre pour regrouper", "Glasfläche zum Gruppieren", "Superficie de vidrio para agrupar", "Superfície de vidro para agrupar", "सामग्री समूहित करने की काँच सतह")
        p("list_title", "List item", "列表项", "Элемент списка", "Élément de liste", "Listeneintrag", "Elemento de lista", "Item de lista", "सूची आइटम")
        p("list_sub", "Icon + title + trailing", "图标 + 标题 + 尾部", "Иконка + заголовок + хвост", "Icône + titre + fin", "Symbol + Titel + Ende", "Icono + título + cola", "Ícone + título + final", "आइकन + शीर्षक + अंत")
        p("search_hint", "Search", "搜索", "Поиск", "Rechercher", "Suchen", "Buscar", "Pesquisar", "खोजें")
        p("open_sheet", "Open bottom sheet", "打开底部弹层", "Открыть нижнюю панель", "Ouvrir la feuille", "Bottom-Sheet öffnen", "Abrir hoja inferior", "Abrir folha inferior", "बॉटम शीट खोलें")
        p("sheet_title", "Bottom sheet", "底部弹层", "Нижняя панель", "Feuille", "Bottom-Sheet", "Hoja inferior", "Folha inferior", "बॉटम शीट")
        p("open_dialog", "Open dialog", "打开对话框", "Открыть диалог", "Ouvrir la boîte", "Dialog öffnen", "Abrir diálogo", "Abrir diálogo", "डायलॉग खोलें")
        p("dialog_title", "Dialog", "对话框", "Диалог", "Boîte de dialogue", "Dialog", "Diálogo", "Diálogo", "डायलॉग")
        p("detail", "Detail", "详情", "Детали", "Détail", "Detail", "Detalle", "Detalhe", "विवरण")
        p("states", "States", "状态", "Состояния", "États", "Zustände", "Estados", "Estados", "अवस्थाएँ")
        p("state_normal", "Normal", "普通", "Обычная", "Normal", "Normal", "Normal", "Normal", "सामान्य")
        p("state_disabled", "Disabled", "禁用", "Отключена", "Désactivée", "Deaktiviert", "Desactivada", "Desativada", "अक्षम")
        p("state_loading", "Loading", "加载中", "Загрузка", "Chargement", "Lädt", "Cargando", "Carregando", "लोड हो रहा है")
        p("show_snackbar", "Show snackbar", "显示提示条", "Показать подсказку", "Afficher un message", "Hinweis anzeigen", "Mostrar aviso", "Mostrar aviso", "सूचना दिखाएँ")
        p("snackbar_text", "Saved · hides in 2s", "已保存 · 2 秒后自动消失", "Сохранено · скроется через 2 с", "Enregistré · disparaît en 2 s", "Gespeichert · verschwindet in 2 s", "Guardado · se oculta en 2 s", "Salvo · oculta em 2 s", "सहेजा गया · 2 सेकंड में हटेगा")
        p("empty_state", "No data yet", "暂无数据", "Пока нет данных", "Aucune donnée", "Noch keine Daten", "Sin datos", "Sem dados", "अभी कोई डेटा नहीं")
        p("error_example", "Something went wrong, try again", "出错了，请重试", "Что-то пошло не так, повторите", "Une erreur est survenue, réessayez", "Etwas ist schiefgelaufen, erneut versuchen", "Algo salió mal, inténtalo de nuevo", "Algo deu errado, tente novamente", "कुछ गलत हुआ, फिर कोशिश करें")
        p("input_required", "Enter a number", "请输入数字", "Введите число", "Saisissez un nombre", "Zahl eingeben", "Introduce un número", "Digite um número", "संख्या दर्ज करें")
        p("input_range", "Range 1–9999", "范围 1–9999", "Диапазон 1–9999", "Plage 1–9999", "Bereich 1–9999", "Rango 1–9999", "Faixa 1–9999", "सीमा 1–9999")

        p("input_hint", "1–9999, above 99 shows as 99+", "1–9999，超过 99 显示为 99+", "1–9999, больше 99 — как 99+", "1–9999, au-delà de 99 : 99+", "1–9999, über 99 als 99+", "1–9999, más de 99 se muestra como 99+", "1–9999, acima de 99 mostra 99+", "1–9999, 99 से अधिक पर 99+")
    }

    /** 系统语言 → 文案表下标；没有对应语言时回落到 0（English）。 */
    private val localeIndex = mapOf(
        "zh" to 1, "ru" to 2, "fr" to 3, "de" to 4, "es" to 5, "pt" to 6, "hi" to 7,
    )

    /** 按系统语言自动检测；不认识的语种一律英语兜底。 */
    fun detectIndex(): Int {
        val language = java.util.Locale.getDefault().language.lowercase()
        return localeIndex[language] ?: 0
    }

    /**
     * 当前语言下标，0 = English。
     *
     * 用户手动切过语言就用存下来的值；没存过（首次启动 / 清过数据）按系统语言自动适配，
     * 系统语言不在支持列表里则英语兜底。
     */
    fun index(context: Context): Int {
        val prefs = context.getSharedPreferences("sample_prefs", Context.MODE_PRIVATE)
        val stored = prefs.getInt("lang", -1)
        return if (stored in 0 until COUNT) stored else detectIndex()
    }

    fun setIndex(context: Context, value: Int) {
        context.getSharedPreferences("sample_prefs", Context.MODE_PRIVATE)
            .edit().putInt("lang", (value % COUNT + COUNT) % COUNT).apply()
    }

    fun t(context: Context, key: String): String {
        val arr = M[key] ?: return key
        return arr[index(context)]
    }

    /** 带参数的文案，例如 `navN` + 序号：`Tab %d` / `导航 %d`。 */
    fun tf(context: Context, key: String, vararg args: Any): String =
        String.format(t(context, key), *args)

    fun langName(context: Context): String = t(context, "langname")
}
