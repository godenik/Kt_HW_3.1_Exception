import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class WallServiceTest {
    @Before

    fun clearBeforeTest() {
        WallService.clear()
    }

    @Test
    fun addShouldChangeId() {
        val post = Post(id = 0, ownerId = 1, fromId = 1, text = "Hello", likes = Likes(0))
        val result = WallService.add(post)
        assertEquals(1, result.id)
    }

    @Test
    fun updatePostShouldReturnTrue() {
        val audio = Audio(1,22, "Eminem", "Stan", 340)
        val video = Video(2,33, "Music video", "Eminem - Stan", 340 )
        val post = Post(id = 0, ownerId = 1, fromId = 1, text = "Hello", likes = Likes(0), attachments = arrayOf(AudioAttachment(audio)))
        val added = WallService.add(post)
        val updated = added.copy(text = "Hello Kotlin", likes = Likes(2), attachments = arrayOf(VideoAttachment(video)))
        val result = WallService.update(updated)
        assertEquals(true, result)

    }

    @Test
    fun updatePostShouldReturnFalse() {
        val post = Post(id = 0, ownerId = 1, fromId = 1, text = "Hello", likes = Likes(0))
        WallService.add(post)
        val fakeUpdated = Post(id = 99, ownerId = 1, fromId = 1, text = "Hello Kotlin", likes = Likes(0))
        val result = WallService.update(fakeUpdated)
        assertEquals(false, result)
    }
    @Test
    fun checkAttachment() {
        val audio = Audio(1,22, "Eminem", "Stan", 340)
        val video = Video(2,33, "Music video", "Eminem - Stan", 340 )
        val post1 = WallService.add(Post(id = 0, ownerId = 222, fromId = 222, text = "Hello", likes = Likes(0), arrayOf(AudioAttachment(audio))))
        val post2 = WallService.add(Post(id = 1, ownerId = 333, fromId = 333, text = "Hello Kotlin", likes = Likes(5), arrayOf(VideoAttachment(video))))
        val result1 = WallService.getId(post1.id)
        val result2 = WallService.getId(post2.id)
        assertEquals("audio", (result1?.attachments?.first() as AudioAttachment).type)
        assertEquals("Eminem - Stan", (result2?.attachments?.first() as VideoAttachment).video.description)

    }
    @Test
    fun createComment() {
        val post = WallService.add(Post(id = 0, ownerId = 22, fromId = 33, text = "Linkin Park - Numb"))
        val comment = Comment(id = 1, postId = post.id, idFrom = 33, text = "Great song")
        val result = WallService.createComment(post.id, comment)
        assertEquals(comment, result)

    }


    @Test(expected = PostNotFoundException::class)
    fun shouldThrow() {
        WallService.clear()
        WallService.createComment(100, Comment(id = 1, postId = 100, idFrom = 34, text = "Not bad"))
    }
}