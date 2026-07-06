
sealed class Attachment(val type: String) {
    abstract fun printInfo(): String
}

data class Audio(val id: Int, val ownerId: Int, val artist: String, val title: String, val duration: Int)
data class AudioAttachment(val audio: Audio) : Attachment("audio") {
    override fun printInfo(): String {
        return "Audio: ${audio.artist} - ${audio.title}, Duration: ${audio.duration}"
    }
}

data class Video(val id: Int, val ownerId: Int, val title: String, val description: String, val duration: Int)
data class VideoAttachment(val video: Video) : Attachment("video") {
    override fun printInfo(): String {
        return "Video: ${video.title} - ${video.description}, Duration: ${video.duration}"
    }
}

data class Photo(val id: Int, val ownerId: Int, val title: String, val text: String, val size: Int)
data class PhotoAttachment(val photo: Photo) : Attachment("photo") {
    override fun printInfo(): String {
        return "Photo: ${photo.title} - ${photo.text}, Size: ${photo.size}"
    }
}

data class Likes(var count: Int)
data class Post(
    val id: Int,
    val ownerId: Int,
    val fromId: Int?,
    val text: String,
    val likes: Likes = Likes(0),
    val attachments: Array<Attachment> = emptyArray(),
    val date: Long = System.currentTimeMillis()
)

data class Comment(val id: Int, val postId: Int, val idFrom: Int, val text: String)

class PostNotFoundException(message: String): RuntimeException(message)


object WallService {
    private var posts = emptyArray<Post>()
    private var comments = emptyArray<Comment>()
    private var lastId = 0
    fun add(post: Post): Post {
        posts += post.copy(id = ++lastId, likes = post.likes.copy())
        return posts.last()

    }


    fun clear() {
        posts = emptyArray()
        lastId = 0
    }

    fun update(post: Post): Boolean {
        for ((index, p) in posts.withIndex()) {
            if (p.id == post.id) {
                posts[index] = post.copy(likes = posts[index].likes, date = posts[index].date)
                return true
            }
        }
        return false
    }

    fun createComment(postId: Int, comment: Comment): Comment {
        getId(postId) ?: throw PostNotFoundException("No post with Id: $postId")
        comments += comment
        return comment

    }

    fun printPost() {
        for (post in posts) {
            println("Post id: #${post.id}")
            println("Owner: ${post.ownerId}")
            println("From: ${post.fromId ?: "unknow"}")
            println("Date: ${post.date}")
            println("Text: ${post.text}")
            println("Likes: ${post.likes.count}")
            for (attachment in post.attachments) {
                println("Attachment: ${attachment.printInfo()}")
            }
            for (comment in comments) {
                if (comment.postId == post.id) {
                    println("Comment: ${comment.text}")
                }
            }
                println("------------------")
            }
        }
    fun getId (id: Int): Post? {
        return posts.find {it.id == id}
    }
}


fun main() {
    val audio = Audio(1, 223,"Linkin Park", "Numb", 187)
    val video = Video(2,344,"Music video", "Eminem - Stan", 404)
    val photo = Photo(3, 454, "It's me", "1st class", 6)
    WallService.add(Post(id = 1, ownerId = 22, fromId = null, "Hello", likes = Likes(10), attachments = arrayOf(AudioAttachment(audio))))
    WallService.add(Post(id = 2, ownerId = 22, fromId = 33, text = "How are you?", attachments = arrayOf(VideoAttachment(video))))
    WallService.add(Post(id = 3, ownerId = 33, fromId = 22, text = "Empty", likes = Likes(15), attachments = arrayOf(PhotoAttachment(photo))))
    WallService.update(Post(3, 33, 22, text = "Bye", attachments = arrayOf(AudioAttachment(audio))))
    WallService.createComment(1, Comment(1, 1, 34, "Great sound"))
    WallService.createComment(2, Comment(2, 2, 34, "Nice video"))
    WallService.createComment(3, Comment(3, 3, 34, "See you later"))
    WallService.printPost()
}