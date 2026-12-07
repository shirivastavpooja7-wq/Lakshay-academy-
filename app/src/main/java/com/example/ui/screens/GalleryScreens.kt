package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.LocalAppStrings
import com.example.model.GalleryAlbum
import com.example.model.GalleryItem
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.util.ImageEncodeUtil
import com.example.util.PdfAndShareUtil
import kotlinx.coroutines.launch

@Composable
fun GalleryHubScreen(
    profile: UserProfile,
    albums: List<GalleryAlbum>,
    items: List<GalleryItem>,
    onCreateAlbum: (title: String, description: String, albumType: String) -> Unit,
    onDeleteAlbum: (String) -> Unit,
    onUploadPhoto: (albumId: String, title: String, caption: String, imageBase64: String) -> Unit,
    onAddVideoLink: (albumId: String, mediaType: String, title: String, caption: String, videoUrl: String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    val isAdmin = profile.resolvedRole() == UserRole.ADMIN

    var galleryMode by remember { mutableStateOf("PHOTO") } // PHOTO or VIDEO
    var selectedAlbum by remember { mutableStateOf<GalleryAlbum?>(null) }
    var showCreateAlbumDialog by remember { mutableStateOf(false) }
    var showUploadPhotoDialog by remember { mutableStateOf(false) }
    var showAddVideoDialog by remember { mutableStateOf(false) }
    var fullScreenPhotoIndex by remember { mutableIntStateOf(-1) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    BackHandler(enabled = selectedAlbum != null) {
        selectedAlbum = null
    }

    val filteredAlbums = remember(albums, galleryMode) {
        if (galleryMode == "PHOTO") albums.filter { it.albumType == "PHOTO" }
        else albums.filter { it.albumType == "VIDEO" || it.albumType == "TUITION_VIDEO" }
    }

    val currentAlbumItems = remember(items, selectedAlbum) {
        val alb = selectedAlbum ?: return@remember emptyList()
        items.filter { it.albumId == alb.id }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(340)) + slideInVertically(tween(380)) { it / 6 }
    ) {
        AnimatedContent(targetState = selectedAlbum, label = "gallery_album_transition") { activeAlbum ->
            if (activeAlbum == null) {
                // ALBUMS OVERVIEW
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(
                            title = if (galleryMode == "PHOTO") strings.photoGallery else strings.videoGallery,
                            actionLabel = if (isStaff) "+ Create Album" else null,
                            onActionClick = if (isStaff) ({ showCreateAlbumDialog = true }) else null
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = galleryMode == "PHOTO",
                                onClick = { galleryMode = "PHOTO" },
                                label = { Text(strings.photoGallery) },
                                leadingIcon = { Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gallery_tab_photos")
                            )
                            FilterChip(
                                selected = galleryMode == "VIDEO",
                                onClick = { galleryMode = "VIDEO" },
                                label = { Text(strings.videoGallery) },
                                leadingIcon = { Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gallery_tab_videos")
                            )
                        }
                    }

                    if (filteredAlbums.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = if (galleryMode == "PHOTO") Icons.Filled.PhotoLibrary else Icons.Filled.OndemandVideo,
                                title = if (galleryMode == "PHOTO") strings.photoGallery else strings.videoGallery,
                                subtitle = if (isStaff) "Tap + Create Album above to add photo or video albums for students." else "Academy photo & video albums uploaded by Admin will appear here."
                            )
                        }
                    } else {
                        items(filteredAlbums.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowAlbums ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowAlbums.forEach { album ->
                                    val albumItems = items.filter { it.albumId == album.id }
                                    val coverBase64 = album.coverPhotoBase64.ifBlank {
                                        albumItems.firstOrNull { it.imageBase64.isNotBlank() }?.imageBase64.orEmpty()
                                    }
                                    val coverBmp = remember(coverBase64) { ImageEncodeUtil.decodeBase64ToImageBitmap(coverBase64) }

                                    Card(
                                        onClick = { selectedAlbum = album },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("gallery_album_${album.id}"),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(116.dp)
                                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (coverBmp != null) {
                                                    Image(
                                                        bitmap = coverBmp,
                                                        contentDescription = album.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = if (album.albumType == "PHOTO") Icons.Filled.PhotoLibrary else Icons.Filled.PlayCircle,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(44.dp)
                                                    )
                                                }
                                                if (isAdmin) {
                                                    IconButton(
                                                        onClick = { onDeleteAlbum(album.id) },
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(4.dp)
                                                            .size(30.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Black.copy(alpha = 0.48f))
                                                    ) {
                                                        Icon(Icons.Filled.Delete, contentDescription = "Delete album", tint = Color.White, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(album.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${albumItems.size} item(s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                                if (rowAlbums.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                // ALBUM DETAIL VIEW (Photos Grid with Full-Screen Viewer OR Videos List)
                val photoItems = remember(currentAlbumItems) { currentAlbumItems.filter { it.mediaType == "PHOTO" } }
                val videoItems = remember(currentAlbumItems) { currentAlbumItems.filter { it.mediaType != "PHOTO" } }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(onClick = { selectedAlbum = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to albums")
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(activeAlbum.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (activeAlbum.description.isNotBlank()) {
                                    Text(activeAlbum.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            StatusPill(label = activeAlbum.albumType.replace('_', ' '), tone = "INFO")
                        }
                    }

                    if (isStaff) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (activeAlbum.albumType == "PHOTO") {
                                    Button(
                                        onClick = { showUploadPhotoDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("gallery_upload_photo_btn")
                                    ) {
                                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Upload Photo from Device")
                                    }
                                } else {
                                    Button(
                                        onClick = { showAddVideoDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("gallery_add_video_btn")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Add Video Link")
                                    }
                                }
                            }
                        }
                    }

                    if (currentAlbumItems.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = if (activeAlbum.albumType == "PHOTO") Icons.Filled.PhotoLibrary else Icons.Filled.OndemandVideo,
                                title = activeAlbum.title,
                                subtitle = if (isStaff) "Add photos or videos to this album using the button above." else "No media uploaded to this album yet."
                            )
                        }
                    } else if (activeAlbum.albumType == "PHOTO") {
                        items(photoItems.chunked(2), key = { r -> r.joinToString("_") { it.id } }) { rowPhotos ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowPhotos.forEach { photo ->
                                    val idx = photoItems.indexOf(photo)
                                    val bmp = remember(photo.imageBase64) { ImageEncodeUtil.decodeBase64ToImageBitmap(photo.imageBase64) }
                                    Card(
                                        onClick = { fullScreenPhotoIndex = idx },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("gallery_photo_${photo.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1.1f)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (bmp != null) {
                                                    Image(
                                                        bitmap = bmp,
                                                        contentDescription = photo.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                if (isAdmin) {
                                                    IconButton(
                                                        onClick = { onDeleteItem(photo.id) },
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(4.dp)
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Black.copy(alpha = 0.5f))
                                                    ) {
                                                        Icon(Icons.Filled.Delete, contentDescription = "Delete photo", tint = Color.White, modifier = Modifier.size(15.dp))
                                                    }
                                                }
                                            }
                                            Text(
                                                text = photo.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                                if (rowPhotos.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(videoItems, key = { it.id }) { vid ->
                            Card(
                                onClick = {
                                    PdfAndShareUtil.openWebUrl(context, vid.videoUrl)
                                        .onFailure { onFeedback("Unable to open video link.") }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = "Play video", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(vid.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (vid.caption.isNotBlank()) {
                                            Text(vid.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(vid.videoUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (isAdmin) {
                                        IconButton(onClick = { onDeleteItem(vid.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete video", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Full-Screen Animated Photo Viewer Dialog (Zoom/Pan + Prev/Next)
                if (fullScreenPhotoIndex in photoItems.indices) {
                    FullScreenPhotoViewerDialog(
                        photos = photoItems,
                        initialIndex = fullScreenPhotoIndex,
                        onDismiss = { fullScreenPhotoIndex = -1 }
                    )
                }
            }
        }
    }

    if (showCreateAlbumDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(if (galleryMode == "PHOTO") "PHOTO" else "VIDEO") }
        AlertDialog(
            onDismissRequest = { showCreateAlbumDialog = false },
            title = { Text("Create Gallery Album") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PHOTO" to "Photos", "VIDEO" to "Videos", "TUITION_VIDEO" to "Tuition Videos").forEach { (code, lbl) ->
                            FilterChip(selected = type == code, onClick = { type = code }, label = { Text(lbl, maxLines = 1) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Album Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onCreateAlbum(title, desc, type)
                        showCreateAlbumDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateAlbumDialog = false }) { Text("Cancel") } }
        )
    }

    if (showUploadPhotoDialog && selectedAlbum != null) {
        var title by remember { mutableStateOf("") }
        var caption by remember { mutableStateOf("") }
        var encodedBase64 by remember { mutableStateOf<String?>(null) }
        var encoding by remember { mutableStateOf(false) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            if (uri != null) {
                encoding = true
                scope.launch {
                    encodedBase64 = ImageEncodeUtil.encodeUriToBase64Jpeg(context, uri)
                    encoding = false
                    if (encodedBase64 == null) onFeedback("Could not read selected image.")
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showUploadPhotoDialog = false },
            title = { Text("Upload Photo to ${selectedAlbum!!.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (encoding) "Processing photo..." else if (encodedBase64 != null) "Photo Ready (Tap to Change)" else "Pick Photo from Device")
                    }
                    encodedBase64?.let { b64 ->
                        val preview = remember(b64) { ImageEncodeUtil.decodeBase64ToImageBitmap(b64) }
                        if (preview != null) {
                            Image(
                                bitmap = preview,
                                contentDescription = "Selected preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Photo Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Caption (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    enabled = encodedBase64 != null && !encoding,
                    onClick = {
                        encodedBase64?.let { b64 ->
                            onUploadPhoto(selectedAlbum!!.id, title.ifBlank { "Academy Photo" }, caption, b64)
                            showUploadPhotoDialog = false
                        }
                    }
                ) { Text("Upload") }
            },
            dismissButton = { TextButton(onClick = { showUploadPhotoDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddVideoDialog && selectedAlbum != null) {
        var title by remember { mutableStateOf("") }
        var caption by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddVideoDialog = false },
            title = { Text("Add Video Link to ${selectedAlbum!!.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Video Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Description (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Video URL (YouTube / Google Drive)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && url.isNotBlank()) {
                        onAddVideoLink(selectedAlbum!!.id, selectedAlbum!!.albumType, title, caption, url)
                        showAddVideoDialog = false
                    }
                }) { Text("Save Video") }
            },
            dismissButton = { TextButton(onClick = { showAddVideoDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FullScreenPhotoViewerDialog(
    photos: List<GalleryItem>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    var index by remember { mutableIntStateOf(initialIndex.coerceIn(0, photos.lastIndex)) }
    var scale by remember(index) { mutableFloatStateOf(1f) }
    var offset by remember(index) { mutableStateOf(Offset.Zero) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val current = photos[index]
    val bmp = remember(current.imageBase64) { ImageEncodeUtil.decodeBase64ToImageBitmap(current.imageBase64) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(240)) + scaleIn(tween(260), initialScale = 0.92f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = current.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(index) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 4f)
                                    scale = newScale
                                    offset = if (newScale > 1f) offset + pan else Offset.Zero
                                }
                            }
                            .pointerInput(index) {
                                detectTapGestures(onDoubleTap = {
                                    scale = if (scale > 1.1f) 1f else 2.2f
                                    offset = Offset.Zero
                                })
                            }
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }

                // Top Close & Counter Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1} / ${photos.size}  •  ${current.title}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close full view", tint = Color.White)
                    }
                }

                // Bottom Caption & Prev/Next Controls
                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            enabled = index > 0,
                            onClick = { if (index > 0) index -= 1 }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous photo", tint = if (index > 0) Color.White else Color.Gray)
                        }
                        Text(
                            text = current.caption.ifBlank { "Pinch or double-tap to zoom" },
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            enabled = index < photos.lastIndex,
                            onClick = { if (index < photos.lastIndex) index += 1 }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next photo", tint = if (index < photos.lastIndex) Color.White else Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
