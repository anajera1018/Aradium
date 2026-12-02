// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Languages in the dropdown: saved code -> English name (shown translated with t())
val languageNames = linkedMapOf(
    "en" to "English",
    "es" to "Spanish",
    "fr" to "French",
    "de" to "German",
    "pt" to "Portuguese",
    "it" to "Italian",
    "ru" to "Russian",
    "zh" to "Chinese",
    "ja" to "Japanese",
    "ko" to "Korean"
)

// Current app language code (changing it redraws all screens)
var appLanguage by mutableStateOf("en")

// Translates English text to current language (%s is filled in with args)
// English, or text not in the table, shows exactly as written
fun t(text: String, vararg args: Any?): String {
    // Look up translation (English if none)
    val translated = translations[appLanguage]?.get(text) ?: text
    // No args: return as is. Args: fill in each %s
    return if (args.isEmpty()) translated else translated.format(*args)
}

// Translates upload error, e.g. "3 file(s) could not be added", keeping the number
fun translateUploadError(error: String): String {
    // Fixed end of the message
    val ending = " file(s) could not be added"
    // Number + ending: translate with number. Anything else: translate as is
    return if (error.endsWith(ending)) t("%s$ending", error.removeSuffix(ending)) else t(error)
}

// Language order of each row in the table below
private val languageOrder = listOf("es", "fr", "de", "pt", "it", "ru", "zh", "ja", "ko")

// Translation table: English text -> es, fr, de, pt, it, ru, zh, ja, ko
// (English key must match the text in the code exactly)
private val table: Map<String, List<String>> = mapOf(
    // Bottom tabs
    "Home" to listOf("Inicio", "Accueil", "Start", "Início", "Home", "Главная", "首页", "ホーム", "홈"),
    "Library" to listOf("Biblioteca", "Bibliothèque", "Bibliothek", "Biblioteca", "Libreria", "Библиотека", "音乐库", "ライブラリ", "보관함"),
    "Create" to listOf("Crear", "Créer", "Erstellen", "Criar", "Crea", "Создать", "创建", "作成", "만들기"),
    "Explore" to listOf("Explorar", "Explorer", "Entdecken", "Explorar", "Esplora", "Обзор", "探索", "探索", "탐색"),
    "User" to listOf("Usuario", "Utilisateur", "Benutzer", "Usuário", "Utente", "Пользователь", "用户", "ユーザー", "사용자"),

    // Home screen: greeting, empty message, buttons, section titles
    "Welcome!" to listOf("¡Bienvenido!", "Bienvenue !", "Willkommen!", "Bem-vindo!", "Benvenuto!", "Добро пожаловать!", "欢迎！", "ようこそ！", "환영합니다!"),
    "Hi, %s!" to listOf("¡Hola, %s!", "Salut, %s !", "Hallo, %s!", "Olá, %s!", "Ciao, %s!", "Привет, %s!", "你好，%s！", "こんにちは、%sさん！", "안녕하세요, %s님!"),
    "Your library is empty.\nUpload some music to get started." to listOf(
        "Tu biblioteca está vacía.\nSube música para empezar.",
        "Votre bibliothèque est vide.\nImportez de la musique pour commencer.",
        "Deine Bibliothek ist leer.\nLade Musik hoch, um loszulegen.",
        "Sua biblioteca está vazia.\nEnvie músicas para começar.",
        "La tua libreria è vuota.\nCarica della musica per iniziare.",
        "Ваша библиотека пуста.\nЗагрузите музыку, чтобы начать.",
        "你的音乐库是空的。\n上传音乐即可开始。",
        "ライブラリは空です。\n音楽をアップロードして始めましょう。",
        "보관함이 비어 있습니다.\n음악을 업로드하여 시작하세요."
    ),
    "Upload Music" to listOf("Subir música", "Importer de la musique", "Musik hochladen", "Enviar músicas", "Carica musica", "Загрузить музыку", "上传音乐", "音楽をアップロード", "음악 업로드"),
    "Play all" to listOf("Reproducir todo", "Tout lire", "Alle abspielen", "Tocar tudo", "Riproduci tutto", "Слушать всё", "全部播放", "すべて再生", "모두 재생"),
    "Shuffle" to listOf("Aleatorio", "Aléatoire", "Zufällig", "Aleatório", "Casuale", "Перемешать", "随机播放", "シャッフル", "셔플"),
    "Recently Played" to listOf("Reproducidas recientemente", "Écoutés récemment", "Zuletzt gespielt", "Tocadas recentemente", "Ascoltati di recente", "Недавно прослушанные", "最近播放", "最近再生した曲", "최근 재생"),
    "Most Played" to listOf("Más reproducidas", "Les plus écoutés", "Meistgespielt", "Mais tocadas", "Più ascoltati", "Самые популярные", "最常播放", "よく再生する曲", "가장 많이 재생"),
    "Recently Added" to listOf("Añadidas recientemente", "Ajoutés récemment", "Zuletzt hinzugefügt", "Adicionadas recentemente", "Aggiunti di recente", "Недавно добавленные", "最近添加", "最近追加した曲", "최근 추가"),
    "Favorites" to listOf("Favoritos", "Favoris", "Favoriten", "Favoritos", "Preferiti", "Избранное", "收藏", "お気に入り", "즐겨찾기"),

    // Explore screen: title, search box, messages, result headings
    "Search" to listOf("Buscar", "Rechercher", "Suchen", "Pesquisar", "Cerca", "Поиск", "搜索", "検索", "검색"),
    "Songs, artists, albums, playlists" to listOf("Canciones, artistas, álbumes, listas", "Titres, artistes, albums, playlists", "Songs, Künstler, Alben, Playlists", "Músicas, artistas, álbuns, playlists", "Brani, artisti, album, playlist", "Песни, исполнители, альбомы, плейлисты", "歌曲、艺人、专辑、歌单", "曲、アーティスト、アルバム、プレイリスト", "노래, 아티스트, 앨범, 재생목록"),
    "Explore your music library." to listOf("Explora tu biblioteca de música.", "Explorez votre bibliothèque musicale.", "Entdecke deine Musikbibliothek.", "Explore sua biblioteca de músicas.", "Esplora la tua libreria musicale.", "Исследуйте свою музыкальную библиотеку.", "探索你的音乐库。", "音楽ライブラリを探索。", "음악 보관함 탐색."),
    "No results for \"%s\"" to listOf("Sin resultados para \"%s\"", "Aucun résultat pour « %s »", "Keine Ergebnisse für „%s“", "Nenhum resultado para \"%s\"", "Nessun risultato per \"%s\"", "Нет результатов для «%s»", "没有找到“%s”的结果", "「%s」の結果はありません", "\"%s\"에 대한 결과 없음"),
    "Playlists" to listOf("Listas", "Playlists", "Playlists", "Playlists", "Playlist", "Плейлисты", "歌单", "プレイリスト", "재생목록"),
    "Songs" to listOf("Canciones", "Titres", "Songs", "Músicas", "Brani", "Песни", "歌曲", "曲", "노래"),

    // Song menus: three-dot menu options
    "Edit" to listOf("Editar", "Modifier", "Bearbeiten", "Editar", "Modifica", "Изменить", "编辑", "編集", "편집"),
    "Remove from favorites" to listOf("Quitar de favoritos", "Retirer des favoris", "Aus Favoriten entfernen", "Remover dos favoritos", "Rimuovi dai preferiti", "Удалить из избранного", "取消收藏", "お気に入りから削除", "즐겨찾기에서 제거"),
    "Add to favorites" to listOf("Añadir a favoritos", "Ajouter aux favoris", "Zu Favoriten hinzufügen", "Adicionar aos favoritos", "Aggiungi ai preferiti", "Добавить в избранное", "添加到收藏", "お気に入りに追加", "즐겨찾기에 추가"),
    "Add to playlist" to listOf("Añadir a una lista", "Ajouter à une playlist", "Zur Playlist hinzufügen", "Adicionar à playlist", "Aggiungi a playlist", "Добавить в плейлист", "添加到歌单", "プレイリストに追加", "재생목록에 추가"),
    "Delete" to listOf("Eliminar", "Supprimer", "Löschen", "Excluir", "Elimina", "Удалить", "删除", "削除", "삭제"),
    "Remove" to listOf("Quitar", "Retirer", "Entfernen", "Remover", "Rimuovi", "Убрать", "移除", "外す", "제거"),
    "Add To" to listOf("Añadir a", "Ajouter à", "Hinzufügen zu", "Adicionar a", "Aggiungi a", "Добавить в", "添加到", "追加先", "추가"),
    "Favorite" to listOf("Favorito", "Favori", "Favorit", "Favoritar", "Preferito", "В избранное", "收藏", "お気に入り", "즐겨찾기"),
    "Unfavorite" to listOf("Quitar de favoritos", "Retirer des favoris", "Aus Favoriten entfernen", "Desfavoritar", "Rimuovi preferito", "Убрать из избранного", "取消收藏", "お気に入り解除", "즐겨찾기 해제"),
    // Selection menu: options for checked items
    "Remove All" to listOf("Quitar todo", "Tout retirer", "Alle entfernen", "Remover tudo", "Rimuovi tutto", "Убрать все", "全部移除", "すべて外す", "모두 제거"),
    "Delete All" to listOf("Eliminar todo", "Tout supprimer", "Alle löschen", "Excluir tudo", "Elimina tutto", "Удалить все", "全部删除", "すべて削除", "모두 삭제"),
    "Add All To" to listOf("Añadir todo a", "Tout ajouter à", "Alle hinzufügen zu", "Adicionar tudo a", "Aggiungi tutto a", "Добавить все в", "全部添加到", "すべて追加", "모두 추가"),
    "Favorite All" to listOf("Marcar todo como favorito", "Tout ajouter aux favoris", "Alle zu Favoriten hinzufügen", "Favoritar tudo", "Aggiungi tutti ai preferiti", "Всё в избранное", "全部收藏", "すべてお気に入り", "모두 즐겨찾기"),
    "Unfavorite All" to listOf("Quitar todos de favoritos", "Tout retirer des favoris", "Alle aus Favoriten entfernen", "Desfavoritar tudo", "Rimuovi tutti dai preferiti", "Убрать все из избранного", "全部取消收藏", "すべてお気に入り解除", "모두 즐겨찾기 해제"),
    // Playlist picker + playlist popups
    "You don't have any playlists yet." to listOf("Aún no tienes listas.", "Vous n'avez pas encore de playlist.", "Du hast noch keine Playlists.", "Você ainda não tem playlists.", "Non hai ancora playlist.", "У вас пока нет плейлистов.", "你还没有歌单。", "プレイリストはまだありません。", "아직 재생목록이 없습니다."),
    "Playlist" to listOf("Lista", "Playlist", "Playlist", "Playlist", "Playlist", "Плейлист", "歌单", "プレイリスト", "재생목록"),
    "Add Playlist" to listOf("Añadir lista", "Ajouter une playlist", "Playlist hinzufügen", "Adicionar playlist", "Aggiungi playlist", "Добавить плейлист", "添加歌单", "プレイリストを追加", "재생목록 추가"),
    "Edit Playlist" to listOf("Editar lista", "Modifier la playlist", "Playlist bearbeiten", "Editar playlist", "Modifica playlist", "Изменить плейлист", "编辑歌单", "プレイリストを編集", "재생목록 편집"),
    "Name" to listOf("Nombre", "Nom", "Name", "Nome", "Nome", "Название", "名称", "名前", "이름"),
    "Description" to listOf("Descripción", "Description", "Beschreibung", "Descrição", "Descrizione", "Описание", "描述", "説明", "설명"),
    "Save" to listOf("Guardar", "Enregistrer", "Speichern", "Salvar", "Salva", "Сохранить", "保存", "保存", "저장"),
    "Cancel" to listOf("Cancelar", "Annuler", "Abbrechen", "Cancelar", "Annulla", "Отмена", "取消", "キャンセル", "취소"),
    // Confirm popup button
    "Yes" to listOf("Sí", "Oui", "Ja", "Sim", "Sì", "Да", "是", "はい", "예"),
    // Sort menu options
    "Sort" to listOf("Ordenar", "Trier", "Sortieren", "Ordenar", "Ordina", "Сортировка", "排序", "並べ替え", "정렬"),
    "Custom" to listOf("Personalizado", "Personnalisé", "Benutzerdefiniert", "Personalizado", "Personalizzato", "Свой порядок", "自定义", "カスタム", "사용자 지정"),
    "Order Added" to listOf("Orden de añadido", "Ordre d'ajout", "Hinzufügereihenfolge", "Ordem de adição", "Ordine di aggiunta", "По дате добавления", "添加顺序", "追加順", "추가 순서"),
    "Name A-Z" to listOf("Nombre A-Z", "Nom A-Z", "Name A-Z", "Nome A-Z", "Nome A-Z", "Название А-Я", "名称 A-Z", "名前 A-Z", "이름 A-Z"),

    // Delete popups: titles + messages
    "Delete song?" to listOf("¿Eliminar canción?", "Supprimer le titre ?", "Song löschen?", "Excluir música?", "Eliminare il brano?", "Удалить песню?", "删除歌曲？", "曲を削除しますか？", "노래를 삭제할까요?"),
    "\"%s\" will be removed from your library and playlists. The file on your phone is not deleted." to listOf(
        "\"%s\" se quitará de tu biblioteca y listas. El archivo de tu teléfono no se elimina.",
        "« %s » sera retiré de votre bibliothèque et de vos playlists. Le fichier sur votre téléphone n'est pas supprimé.",
        "„%s“ wird aus deiner Bibliothek und deinen Playlists entfernt. Die Datei auf deinem Handy wird nicht gelöscht.",
        "\"%s\" será removida da sua biblioteca e playlists. O arquivo no seu celular não é excluído.",
        "\"%s\" verrà rimosso dalla libreria e dalle playlist. Il file sul telefono non viene eliminato.",
        "«%s» будет удалена из библиотеки и плейлистов. Файл на телефоне не удаляется.",
        "“%s”将从你的音乐库和歌单中移除。手机上的文件不会被删除。",
        "「%s」はライブラリとプレイリストから削除されます。端末上のファイルは削除されません。",
        "\"%s\"이(가) 보관함과 재생목록에서 제거됩니다. 휴대폰의 파일은 삭제되지 않습니다."
    ),
    "\"%s\" will be removed from your library and playlists." to listOf(
        "\"%s\" se quitará de tu biblioteca y listas.",
        "« %s » sera retiré de votre bibliothèque et de vos playlists.",
        "„%s“ wird aus deiner Bibliothek und deinen Playlists entfernt.",
        "\"%s\" será removida da sua biblioteca e playlists.",
        "\"%s\" verrà rimosso dalla libreria e dalle playlist.",
        "«%s» будет удалена из библиотеки и плейлистов.",
        "“%s”将从你的音乐库和歌单中移除。",
        "「%s」はライブラリとプレイリストから削除されます。",
        "\"%s\"이(가) 보관함과 재생목록에서 제거됩니다."
    ),
    "Delete Playlist?" to listOf("¿Eliminar lista?", "Supprimer la playlist ?", "Playlist löschen?", "Excluir playlist?", "Eliminare la playlist?", "Удалить плейлист?", "删除歌单？", "プレイリストを削除しますか？", "재생목록을 삭제할까요?"),
    "\"%s\" will be deleted. Your songs will stay in the library." to listOf(
        "\"%s\" se eliminará. Tus canciones seguirán en la biblioteca.",
        "« %s » sera supprimée. Vos titres resteront dans la bibliothèque.",
        "„%s“ wird gelöscht. Deine Songs bleiben in der Bibliothek.",
        "\"%s\" será excluída. Suas músicas continuarão na biblioteca.",
        "\"%s\" verrà eliminata. I tuoi brani resteranno nella libreria.",
        "«%s» будет удалён. Песни останутся в библиотеке.",
        "“%s”将被删除。你的歌曲会保留在音乐库中。",
        "「%s」は削除されます。曲はライブラリに残ります。",
        "\"%s\"이(가) 삭제됩니다. 노래는 보관함에 남아 있습니다."
    ),
    "Delete selected playlists?" to listOf("¿Eliminar las listas seleccionadas?", "Supprimer les playlists sélectionnées ?", "Ausgewählte Playlists löschen?", "Excluir as playlists selecionadas?", "Eliminare le playlist selezionate?", "Удалить выбранные плейлисты?", "删除所选歌单？", "選択したプレイリストを削除しますか？", "선택한 재생목록을 삭제할까요?"),
    "Delete selected songs?" to listOf("¿Eliminar las canciones seleccionadas?", "Supprimer les titres sélectionnés ?", "Ausgewählte Songs löschen?", "Excluir as músicas selecionadas?", "Eliminare i brani selezionati?", "Удалить выбранные песни?", "删除所选歌曲？", "選択した曲を削除しますか？", "선택한 노래를 삭제할까요?"),
    "All %s selected playlist(s) will be deleted. Your songs will stay in the library." to listOf(
        "Se eliminarán las %s listas seleccionadas. Tus canciones seguirán en la biblioteca.",
        "Les %s playlist(s) sélectionnée(s) seront supprimées. Vos titres resteront dans la bibliothèque.",
        "Alle %s ausgewählten Playlists werden gelöscht. Deine Songs bleiben in der Bibliothek.",
        "As %s playlist(s) selecionadas serão excluídas. Suas músicas continuarão na biblioteca.",
        "Tutte le %s playlist selezionate verranno eliminate. I tuoi brani resteranno nella libreria.",
        "Выбранные плейлисты (%s) будут удалены. Песни останутся в библиотеке.",
        "所选的 %s 个歌单将被删除。你的歌曲会保留在音乐库中。",
        "選択した %s 件のプレイリストが削除されます。曲はライブラリに残ります。",
        "선택한 재생목록 %s개가 삭제됩니다. 노래는 보관함에 남아 있습니다."
    ),
    "All %s selected song(s) will be removed from your library and playlists. The files on your device will not be deleted." to listOf(
        "Las %s canciones seleccionadas se quitarán de tu biblioteca y listas. Los archivos de tu dispositivo no se eliminarán.",
        "Les %s titre(s) sélectionné(s) seront retirés de votre bibliothèque et de vos playlists. Les fichiers sur votre appareil ne seront pas supprimés.",
        "Alle %s ausgewählten Songs werden aus deiner Bibliothek und deinen Playlists entfernt. Die Dateien auf deinem Gerät werden nicht gelöscht.",
        "As %s música(s) selecionadas serão removidas da sua biblioteca e playlists. Os arquivos no seu dispositivo não serão excluídos.",
        "Tutti i %s brani selezionati verranno rimossi dalla libreria e dalle playlist. I file sul dispositivo non verranno eliminati.",
        "Выбранные песни (%s) будут удалены из библиотеки и плейлистов. Файлы на устройстве не удаляются.",
        "所选的 %s 首歌曲将从你的音乐库和歌单中移除。设备上的文件不会被删除。",
        "選択した %s 曲がライブラリとプレイリストから削除されます。端末上のファイルは削除されません。",
        "선택한 노래 %s곡이 보관함과 재생목록에서 제거됩니다. 기기의 파일은 삭제되지 않습니다."
    ),

    // Create screen: upload box + upload results
    "Supported Formats" to listOf("Formatos compatibles", "Formats pris en charge", "Unterstützte Formate", "Formatos suportados", "Formati supportati", "Поддерживаемые форматы", "支持的格式", "対応フォーマット", "지원 형식"),
    "Adding..." to listOf("Añadiendo...", "Ajout en cours...", "Wird hinzugefügt...", "Adicionando...", "Aggiunta...", "Добавление...", "正在添加...", "追加中...", "추가 중..."),
    "Just Added - %s" to listOf("Recién añadido - %s", "Ajouté à l'instant - %s", "Gerade hinzugefügt - %s", "Recém-adicionadas - %s", "Appena aggiunti - %s", "Только что добавлено - %s", "刚刚添加 - %s", "追加したばかり - %s", "방금 추가됨 - %s"),
    "Clear" to listOf("Borrar", "Effacer", "Leeren", "Limpar", "Cancella", "Очистить", "清除", "クリア", "지우기"),
    "%s file(s) could not be added" to listOf("No se pudieron añadir %s archivo(s)", "%s fichier(s) n'ont pas pu être ajoutés", "%s Datei(en) konnten nicht hinzugefügt werden", "Não foi possível adicionar %s arquivo(s)", "Impossibile aggiungere %s file", "Не удалось добавить файлов: %s", "%s 个文件无法添加", "%s 件のファイルを追加できませんでした", "%s개 파일을 추가할 수 없습니다"),

    // Edit Song screen: cover, text boxes, online lookup
    "Edit Song" to listOf("Editar canción", "Modifier le titre", "Song bearbeiten", "Editar música", "Modifica brano", "Изменить песню", "编辑歌曲", "曲を編集", "노래 편집"),
    "Change cover" to listOf("Cambiar portada", "Changer la pochette", "Cover ändern", "Alterar capa", "Cambia copertina", "Сменить обложку", "更换封面", "カバーを変更", "커버 변경"),
    "Remove cover" to listOf("Quitar portada", "Retirer la pochette", "Cover entfernen", "Remover capa", "Rimuovi copertina", "Удалить обложку", "移除封面", "カバーを削除", "커버 제거"),
    "Title" to listOf("Título", "Titre", "Titel", "Título", "Titolo", "Название", "标题", "タイトル", "제목"),
    "Artist" to listOf("Artista", "Artiste", "Künstler", "Artista", "Artista", "Исполнитель", "艺人", "アーティスト", "아티스트"),
    "Album" to listOf("Álbum", "Album", "Album", "Álbum", "Album", "Альбом", "专辑", "アルバム", "앨범"),
    "Genre" to listOf("Género", "Genre", "Genre", "Gênero", "Genere", "Жанр", "流派", "ジャンル", "장르"),
    "Date" to listOf("Fecha", "Date", "Datum", "Data", "Data", "Дата", "日期", "日付", "날짜"),
    "Find song info online." to listOf("Busca información de la canción en línea.", "Trouver les infos du titre en ligne.", "Song-Infos online suchen.", "Encontre informações da música online.", "Trova info sul brano online.", "Найти информацию о песне в сети.", "在线查找歌曲信息。", "曲の情報をオンラインで検索。", "온라인에서 노래 정보 찾기."),
    "Uses the name and artist above." to listOf("Usa el nombre y el artista de arriba.", "Utilise le nom et l'artiste ci-dessus.", "Verwendet Name und Künstler oben.", "Usa o nome e o artista acima.", "Usa il nome e l'artista sopra.", "Используются название и исполнитель выше.", "使用上方的名称和艺人。", "上の曲名とアーティストを使用します。", "위의 이름과 아티스트를 사용합니다."),
    "Search Online" to listOf("Buscar en línea", "Rechercher en ligne", "Online suchen", "Pesquisar online", "Cerca online", "Искать в сети", "在线搜索", "オンラインで検索", "온라인 검색"),
    "No results found" to listOf("No se encontraron resultados", "Aucun résultat trouvé", "Keine Ergebnisse gefunden", "Nenhum resultado encontrado", "Nessun risultato trovato", "Ничего не найдено", "未找到结果", "結果が見つかりません", "결과를 찾을 수 없습니다"),
    "Could not connect. Check your internet." to listOf("No se pudo conectar. Revisa tu internet.", "Connexion impossible. Vérifiez votre connexion Internet.", "Keine Verbindung. Prüfe dein Internet.", "Não foi possível conectar. Verifique sua internet.", "Impossibile connettersi. Controlla la connessione.", "Не удалось подключиться. Проверьте интернет.", "无法连接。请检查网络。", "接続できません。インターネットを確認してください。", "연결할 수 없습니다. 인터넷을 확인하세요."),
    "Use this info" to listOf("Usar esta información", "Utiliser ces infos", "Diese Infos verwenden", "Usar estas informações", "Usa queste info", "Использовать эти данные", "使用此信息", "この情報を使う", "이 정보 사용"),

    // Library screen: empty messages + counts
    "No favorites yet." to listOf("Aún no hay favoritos.", "Pas encore de favoris.", "Noch keine Favoriten.", "Nenhum favorito ainda.", "Ancora nessun preferito.", "Избранного пока нет.", "还没有收藏。", "お気に入りはまだありません。", "아직 즐겨찾기가 없습니다."),
    "No songs yet." to listOf("Aún no hay canciones.", "Pas encore de titres.", "Noch keine Songs.", "Nenhuma música ainda.", "Ancora nessun brano.", "Песен пока нет.", "还没有歌曲。", "曲はまだありません。", "아직 노래가 없습니다."),
    "No playlists yet." to listOf("Aún no hay listas.", "Pas encore de playlists.", "Noch keine Playlists.", "Nenhuma playlist ainda.", "Ancora nessuna playlist.", "Плейлистов пока нет.", "还没有歌单。", "プレイリストはまだありません。", "아직 재생목록이 없습니다."),
    "%s Favorited" to listOf("%s favoritos", "%s favoris", "%s Favoriten", "%s favoritas", "%s preferiti", "В избранном: %s", "%s 首收藏", "お気に入り %s 曲", "즐겨찾기 %s곡"),
    "%s Songs" to listOf("%s canciones", "%s titres", "%s Songs", "%s músicas", "%s brani", "Песен: %s", "%s 首歌曲", "%s 曲", "노래 %s곡"),

    // Player screen: nothing playing message
    "Nothing is playing right now." to listOf("No se está reproduciendo nada.", "Rien n'est en cours de lecture.", "Gerade wird nichts abgespielt.", "Nada está tocando agora.", "Nessuna riproduzione in corso.", "Сейчас ничего не играет.", "当前没有播放内容。", "再生中の曲はありません。", "지금 재생 중인 곡이 없습니다."),

    // Playlist screen: counts, buttons, add songs popup
    "%s songs" to listOf("%s canciones", "%s titres", "%s Songs", "%s músicas", "%s brani", "Песен: %s", "%s 首歌曲", "%s 曲", "노래 %s곡"),
    "Play" to listOf("Reproducir", "Lire", "Abspielen", "Tocar", "Riproduci", "Слушать", "播放", "再生", "재생"),
    "Add" to listOf("Añadir", "Ajouter", "Hinzufügen", "Adicionar", "Aggiungi", "Добавить", "添加", "追加", "추가"),
    "Playlist is empty." to listOf("La lista está vacía.", "La playlist est vide.", "Die Playlist ist leer.", "A playlist está vazia.", "La playlist è vuota.", "Плейлист пуст.", "歌单是空的。", "プレイリストは空です。", "재생목록이 비어 있습니다."),
    "Add Songs" to listOf("Añadir canciones", "Ajouter des titres", "Songs hinzufügen", "Adicionar músicas", "Aggiungi brani", "Добавить песни", "添加歌曲", "曲を追加", "노래 추가"),
    "Add songs" to listOf("Añadir canciones", "Ajouter des titres", "Songs hinzufügen", "Adicionar músicas", "Aggiungi brani", "Добавить песни", "添加歌曲", "曲を追加", "노래 추가"),
    "No more songs to add." to listOf("No hay más canciones para añadir.", "Plus aucun titre à ajouter.", "Keine weiteren Songs zum Hinzufügen.", "Não há mais músicas para adicionar.", "Nessun altro brano da aggiungere.", "Больше нечего добавить.", "没有更多可添加的歌曲。", "追加できる曲はもうありません。", "더 추가할 노래가 없습니다."),
    "Done" to listOf("Listo", "Terminé", "Fertig", "Concluído", "Fatto", "Готово", "完成", "完了", "완료"),

    // User screen: Account + Settings
    "Account" to listOf("Cuenta", "Compte", "Konto", "Conta", "Account", "Аккаунт", "账户", "アカウント", "계정"),
    "Guest" to listOf("Invitado", "Invité", "Gast", "Convidado", "Ospite", "Гость", "访客", "ゲスト", "게스트"),
    "Your Name" to listOf("Tu Nombre", "Votre Nom", "Dein Name", "Seu Nome", "Il Tuo Nome", "Ваше Имя", "你的名字", "あなたの名前", "당신의 이름"),
    "Save Name" to listOf("Guardar Nombre", "Enregistrer le Nom", "Namen Speichern", "Salvar Nome", "Salva Nome", "Сохранить Имя", "保存名字", "名前を保存", "이름 저장"),
    "Settings" to listOf("Ajustes", "Paramètres", "Einstellungen", "Configurações", "Impostazioni", "Настройки", "设置", "設定", "설정"),
    "Dark mode" to listOf("Modo oscuro", "Mode sombre", "Dunkelmodus", "Modo escuro", "Modalità scura", "Тёмная тема", "深色模式", "ダークモード", "다크 모드"),
    "Language" to listOf("Idioma", "Langue", "Sprache", "Idioma", "Lingua", "Язык", "语言", "言語", "언어"),

    // Language names (in language dropdown)
    "English" to listOf("Inglés", "Anglais", "Englisch", "Inglês", "Inglese", "Английский", "英语", "英語", "영어"),
    "Spanish" to listOf("Español", "Espagnol", "Spanisch", "Espanhol", "Spagnolo", "Испанский", "西班牙语", "スペイン語", "스페인어"),
    "French" to listOf("Francés", "Français", "Französisch", "Francês", "Francese", "Французский", "法语", "フランス語", "프랑스어"),
    "German" to listOf("Alemán", "Allemand", "Deutsch", "Alemão", "Tedesco", "Немецкий", "德语", "ドイツ語", "독일어"),
    "Portuguese" to listOf("Portugués", "Portugais", "Portugiesisch", "Português", "Portoghese", "Португальский", "葡萄牙语", "ポルトガル語", "포르투갈어"),
    "Italian" to listOf("Italiano", "Italien", "Italienisch", "Italiano", "Italiano", "Итальянский", "意大利语", "イタリア語", "이탈리아어"),
    "Russian" to listOf("Ruso", "Russe", "Russisch", "Russo", "Russo", "Русский", "俄语", "ロシア語", "러시아어"),
    "Chinese" to listOf("Chino", "Chinois", "Chinesisch", "Chinês", "Cinese", "Китайский", "中文", "中国語", "중국어"),
    "Japanese" to listOf("Japonés", "Japonais", "Japanisch", "Japonês", "Giapponese", "Японский", "日语", "日本語", "일본어"),
    "Korean" to listOf("Coreano", "Coréen", "Koreanisch", "Coreano", "Coreano", "Корейский", "韩语", "韓国語", "한국어"),
    // User screen: Library counts + Clear History button
    "Songs - %s" to listOf("Canciones - %s", "Titres - %s", "Songs - %s", "Músicas - %s", "Brani - %s", "Песни - %s", "歌曲 - %s", "曲 - %s", "노래 - %s"),
    "Playlists - %s" to listOf("Listas - %s", "Playlists - %s", "Playlists - %s", "Playlists - %s", "Playlist - %s", "Плейлисты - %s", "歌单 - %s", "プレイリスト - %s", "재생목록 - %s"),
    "Favorites - %s" to listOf("Favoritos - %s", "Favoris - %s", "Favoriten - %s", "Favoritos - %s", "Preferiti - %s", "Избранное - %s", "收藏 - %s", "お気に入り - %s", "즐겨찾기 - %s"),
    "Total Time - %s" to listOf("Tiempo total - %s", "Durée totale - %s", "Gesamtzeit - %s", "Tempo total - %s", "Durata totale - %s", "Общее время - %s", "总时长 - %s", "合計時間 - %s", "총 재생 시간 - %s"),
    "Clear History" to listOf("Borrar historial", "Effacer l'historique", "Verlauf löschen", "Limpar histórico", "Cancella cronologia", "Очистить историю", "清除历史记录", "履歴を消去", "기록 지우기"),
    // Size units: bytes, kilobytes, megabytes, gigabytes (French: octets)
    "B" to listOf("B", "o", "B", "B", "B", "Б", "B", "B", "B"),
    "Kb" to listOf("Kb", "Ko", "Kb", "Kb", "Kb", "Кб", "Kb", "Kb", "Kb"),
    "Mb" to listOf("Mb", "Mo", "Mb", "Mb", "Mb", "Мб", "Mb", "Mb", "Mb"),
    "Gb" to listOf("Gb", "Go", "Gb", "Gb", "Gb", "Гб", "Gb", "Gb", "Gb"),
    // User screen: Storage
    "Storage" to listOf("Almacenamiento", "Stockage", "Speicher", "Armazenamento", "Spazio di archiviazione", "Хранилище", "存储空间", "ストレージ", "저장공간"),
    "Calculating..." to listOf("Calculando...", "Calcul en cours...", "Wird berechnet...", "Calculando...", "Calcolo in corso...", "Подсчёт...", "正在计算...", "計算中...", "계산 중..."),
    "Art - %s" to listOf("Arte - %s", "Visuels - %s", "Bilder - %s", "Arte - %s", "Arte - %s", "Обложки - %s", "封面 - %s", "アート - %s", "아트 - %s"),
    "Other - %s" to listOf("Otros - %s", "Autre - %s", "Sonstiges - %s", "Outros - %s", "Altro - %s", "Прочее - %s", "其他 - %s", "その他 - %s", "기타 - %s"),
    "Total - %s" to listOf("Total - %s", "Total - %s", "Gesamt - %s", "Total - %s", "Totale - %s", "Всего - %s", "总计 - %s", "合計 - %s", "합계 - %s"),
    // User screen: About
    // App name: same in every language (spelled out in each language's own letters where needed)
    "Aradium" to listOf("Aradium", "Aradium", "Aradium", "Aradium", "Aradium", "Арадиум", "阿拉迪乌姆", "アラディウム", "아라디움"),
    "About" to listOf("Acerca de", "À propos", "Über", "Sobre", "Informazioni", "О приложении", "关于", "このアプリについて", "정보"),
    "Version 1.0" to listOf("Versión 1.0", "Version 1.0", "Version 1.0", "Versão 1.0", "Versione 1.0", "Версия 1.0", "版本 1.0", "バージョン 1.0", "버전 1.0"),
    "Created By Anthony I. Najera" to listOf("Creado por Anthony I. Najera", "Créé par Anthony I. Najera", "Erstellt von Anthony I. Najera", "Criado por Anthony I. Najera", "Creato da Anthony I. Najera", "Автор: Anthony I. Najera", "由 Anthony I. Najera 创建", "作成者：Anthony I. Najera", "제작: Anthony I. Najera"),
    // Clear History popup
    "Clear History?" to listOf("¿Borrar historial?", "Effacer l'historique ?", "Verlauf löschen?", "Limpar histórico?", "Cancellare la cronologia?", "Очистить историю?", "清除历史记录？", "履歴を消去しますか？", "기록을 지울까요?"),
    "Resets Recently Played and Most Played." to listOf(
        "Reinicia Reproducidas recientemente y Más reproducidas.",
        "Réinitialise Écoutés récemment et Les plus écoutés.",
        "Setzt Zuletzt gespielt und Meistgespielt zurück.",
        "Redefine Tocadas recentemente e Mais tocadas.",
        "Azzera Ascoltati di recente e Più ascoltati.",
        "Сбрасывает «Недавно прослушанные» и «Самые популярные».",
        "重置“最近播放”和“最常播放”。",
        "「最近再生した曲」と「よく再生する曲」をリセットします。",
        "최근 재생 및 가장 많이 재생 기록을 초기화합니다."
    )
)

// Table turned into one lookup per language (missing entry = English)
private val translations: Map<String, Map<String, String>> =
    languageOrder.withIndex().associate { (index, code) ->
        code to table.mapValues { (english, list) -> list.getOrElse(index) { english } }
    }
