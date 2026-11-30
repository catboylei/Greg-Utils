package lei.greg

import io.wispforest.owo.ui.core.OwoUIGraphics
import io.wispforest.owo.ui.util.NinePatchTexture
import lei.greg.config.ConfigManager
import lei.greg.utils.GregFont
import lei.greg.utils.NerdFonts
import net.minecraft.client.MinecraftClient
import net.minecraft.client.font.TextRenderer
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.toast.Toast
import net.minecraft.client.toast.ToastManager
import net.minecraft.sound.SoundEvents
import net.minecraft.text.ClickEvent
import net.minecraft.text.MutableText
import net.minecraft.text.Style
import net.minecraft.text.StyleSpriteSource
import net.minecraft.text.Text
import net.minecraft.text.TextColor
import net.minecraft.util.Identifier
import java.net.URI

private const val DISCORD_ACCENT = 0x5865F2

object Utils {

    // stores the unicode values for various things in the wynncraft texture pack
    // many warnings but none of them matter !
    object characters {
        object spacing {
            val CHAR_JOINER get() = Text.literal("\u2064")
            val CHAR_OVERLAPPER get() = Text.literal("\uE012")
            val CHAR_OVERLAPPER_SHORT get() = Text.literal("\uE071")
            val SPACE get() = Text.literal("\uE013")
        }

        object banner {
            val START get() = Text.literal("\uE010")
            val BODY get() = Text.literal("\uE00F")
            val BODY_SHORT get() = Text.literal("\uE070")
            val END get() = Text.literal("\uE011")
        }

        object five {
            val A get() = Text.literal("\uE040")
            val B get() = Text.literal("\uE041")
            val C get() = Text.literal("\uE042")
            val D get() = Text.literal("\uE043")
            val E get() = Text.literal("\uE044")
            val F get() = Text.literal("\uE045")
            val G get() = Text.literal("\uE046")
            val H get() = Text.literal("\uE047")
            val I get() = Text.literal("\uE048")
            val J get() = Text.literal("\uE049")
            val K get() = Text.literal("\uE04A")
            val L get() = Text.literal("\uE04B")
            val M get() = Text.literal("\uE04C")
            val N get() = Text.literal("\uE04D")
            val O get() = Text.literal("\uE04E")
            val P get() = Text.literal("\uE04F")
            val Q get() = Text.literal("\uE050")
            val R get() = Text.literal("\uE051")
            val S get() = Text.literal("\uE052")
            val T get() = Text.literal("\uE053")
            val U get() = Text.literal("\uE054")
            val V get() = Text.literal("\uE055")
            val W get() = Text.literal("\uE056")
            val X get() = Text.literal("\uE057")
            val Y get() = Text.literal("\uE058")
            val Z get() = Text.literal("\uE059")

            val QUESTION_MARK get() = Text.literal("\uE05A")
            val SQUARE_BRACKET_OPEN get() = Text.literal("\uE05B")
            val SQUARE_BRACKET_CLOSE get() = Text.literal("\uE05C")
            val BACKSLASH get() = Text.literal("\uE05D")
            val PERCENT get() = Text.literal("\uE05E")
            val AND get() = Text.literal("\uE05F")
            val EXCLAMATION get() = Text.literal("\uE06A")
            val BRACKET_OPEN get() = Text.literal("\uE06B")
            val BRACKET_CLOSE get() = Text.literal("\uE06C")
            val LESS_THAN get() = Text.literal("\uE06D")
            val EQUALS get() = Text.literal("\uE06E")
            val GREATER_THAN get() = Text.literal("\uE06F")

            val ZERO get() = Text.literal("\uE060")
            val ONE get() = Text.literal("\uE061")
            val TWO get() = Text.literal("\uE062")
            val THREE get() = Text.literal("\uE063")
            val FOUR get() = Text.literal("\uE064")
            val FIVE get() = Text.literal("\uE065")
            val SIX get() = Text.literal("\uE066")
            val SEVEN get() = Text.literal("\uE067")
            val EIGHT get() = Text.literal("\uE068")
            val NINE get() = Text.literal("\uE069")
        }

        // TODO: fix this lmao
        object badges {
            val DISCORD get() = spacing.CHAR_OVERLAPPER_SHORT.append(
                Text.literal("\uF8FD\uF8FD\uF8F2\uF8FD\uF8FD").setStyle(Style.EMPTY.withFont(StyleSpriteSource.Font(GregUtils.id("textures/discord-chat-icon")))).withColor(DISCORD_ACCENT))
            val DISCORD_SIMPLE get() =
                // i think i did this at like 4am and i was reallly tired and just wanted it to work real bad
                // sorry
                Text.literal("\uF8FE\uF8FE\uF8FE\uF8FE\uF8F3\uF8FD\uF8FD\uF8FD\uF8FD\uF8FD\uF8FD\uF8FD\uF8FD\uF8FD\uF8FD").setStyle(Style.EMPTY.withFont(StyleSpriteSource.Font(GregUtils.id("textures/discord-chat-icon")))).withColor(DISCORD_ACCENT)
        }
    }

    // overload so you can just give it a string
    fun notifyChat(message: String) {
        notifyChat(Text.literal(message).styled { it.withItalic(true) })
    }
    fun notifyChat(message: MutableText, overrideStyle: Boolean = false) {
        val client = MinecraftClient.getInstance()
        val msg = if (!overrideStyle) message.withColor(0xAAAAAA) else message
        client.execute {
            client.inGameHud.chatHud.addMessage(
                Text.empty()
                    .append(Text.literal("   "))
                    .append(gregPill)
                    .append(msg)
            )
        }
    }

    // w name?
    fun notifyTitle(title: String = "", subtitle: String = "", fadeInTicks: Int = 0, stayTicks :Int=10, fadeOutTicks :Int = 0) {
        val client = MinecraftClient.getInstance()
        client.execute {
            val hud = client.inGameHud
            hud.setTitleTicks(fadeInTicks, stayTicks, fadeOutTicks)
            hud.setTitle(Text.literal(title))
            hud.setSubtitle(Text.literal(subtitle))
        }
    }

    fun discordReplyMessage(message: String, player: String) {
        val client = MinecraftClient.getInstance()
        client.execute {
            val msg = Text.literal("     ")
            var trimmed = message.take(20) // only keep first 20 chars
            if (trimmed != message) trimmed += "..."

            msg.apply {
                append(GregFont.getText("╭").withColor(0xAAAAAA))
                append(Text.literal(" $player: ").withColor(0x007575))
                append(Text.literal(trimmed).withColor(0x009e9e))
            }

            client.inGameHud.chatHud.addMessage(msg)
        }
    }

	fun discordAttachment(name: String, url: String) {
        val client = MinecraftClient.getInstance()
		client.execute {
			var msg = Text.literal("   ").apply {
				// TODO: style with bg by overlapping shit under every letter :boom:
				append(NerdFonts.icon(0xf0066))
				append(Text.literal(" $name").styled {
					it.withClickEvent(ClickEvent.OpenUrl(URI.create(url)))
				})
			}
			client.inGameHud.chatHud.addMessage(msg)
		}
	}

    fun discordMessage(type: String, message: String, player: String = "", channel: String = "", simpleIcon: Boolean = false) {
        val client = MinecraftClient.getInstance()
        client.execute {
            var msg = Text.empty()

			when (type) {
				"chat" -> {
					if (!ConfigManager.getBool("bridge chat")) return@execute
					msg = Text.empty()
						.append(Text.literal("#$channel ").withColor(0xAAAAAA).styled { it.withItalic(true) })
						.append(Text.literal("$player: ").withColor(0x00AAAA))
						.append(Text.literal(message).withColor(0x55FFFF))
				}
				"raid" -> {
					if (!ConfigManager.getBool("raid pings")) return@execute
					client.player?.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f)
					client.inGameHud.chatHud.addMessage(Text.empty())
					msg = Text.empty()
						.append(Text.literal("RAID ").withColor(0xFF5555).styled { it.withBold(true) })
						.append(Text.literal("$player: ").withColor(0xAA00AA))
						.append(Text.literal("$message \n").withColor(0xFF55FF))
				}
				else -> return@execute
			}

            client.inGameHud.chatHud.addMessage(Text.empty()
                .append(if (simpleIcon) characters.badges.DISCORD_SIMPLE else characters.badges.DISCORD)
                .append(discordPill)
                .append(msg)
            )
        }
    }

    // wynncraft-styled banner/pill for discord
    val discordPill = Text.empty()

        .append(characters.banner.START.withColor(0x5555FF))
        .append(characters.spacing.CHAR_JOINER)

        .append(characters.banner.BODY.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.D.withoutShadow().withColor(0x00000))

        .append(characters.banner.BODY.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.I.withoutShadow().withColor(0x000000))

        .append(characters.banner.BODY.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.S.withoutShadow().withColor(0x000000))

        .append(characters.banner.BODY.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.C.withoutShadow().withColor(0x000000))

        .append(characters.banner.BODY.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.O.withoutShadow().withColor(0x000000))

        .append(characters.banner.BODY.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.R.withoutShadow().withColor(0x000000))

        .append(characters.banner.BODY_SHORT.withColor(0x5555FF))
        .append(characters.spacing.CHAR_OVERLAPPER_SHORT)
        .append(characters.five.D.withoutShadow().withColor(0x000000))
        .append(characters.spacing.CHAR_JOINER)

        .append(characters.banner.END.withColor(0x5555FF))
        .append(characters.spacing.SPACE)

    val gregPill = Text.empty()

        .append(characters.banner.START.withColor(0x0a1461))
        .append(characters.spacing.CHAR_JOINER)

        .append(characters.banner.BODY.withColor(0x14186d))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.G.withoutShadow().withColor(0xE6DEFF))

        .append(characters.banner.BODY.withColor(0x1e1b78))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.R.withoutShadow().withColor(0xE6DEFF))

        .append(characters.banner.BODY.withColor(0x291f84))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.E.withoutShadow().withColor(0xE6DEFF))

        .append(characters.banner.BODY.withColor(0x33228f))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.G.withoutShadow().withColor(0xE6DEFF))

        .append(characters.banner.BODY.withColor(0x3e259a))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.O.withoutShadow().withColor(0xE6DEFF))

        .append(characters.banner.BODY.withColor(0x4a28a5))
        .append(characters.spacing.CHAR_OVERLAPPER)
        .append(characters.five.R.withoutShadow().withColor(0xE6DEFF))

        .append(characters.banner.BODY_SHORT.withColor(0x562aaf))
        .append(characters.spacing.CHAR_OVERLAPPER_SHORT)
        .append(characters.five.Y.withoutShadow().withColor(0xE6DEFF))
        .append(characters.spacing.CHAR_JOINER)

        .append(characters.banner.END.withColor(0x622db9))
        .append(characters.spacing.SPACE)

    class AnnieToast(private val title: Text, private val desc: Text) : Toast {
        private var visibility = Toast.Visibility.HIDE
        private val textX = 5
        private val rightPad = 5
        private val tr = MinecraftClient.getInstance().textRenderer

        private val textWidth get() = width - textX - rightPad
        private val titleLines get() = tr.wrapLines(title, textWidth)
        private val descLines get() = tr.wrapLines(desc, textWidth)

        override fun getVisibility() = visibility

        // make toast bigger to accommodate wrapping
        override fun getHeight(): Int = maxOf(32, 7 + (titleLines.size + descLines.size) * 9 + 7)
        override fun getWidth(): Int = 200

        override fun update(manager: ToastManager, time: Long) {
            visibility = if (time >= 5000L * manager.notificationDisplayTimeMultiplier) Toast.Visibility.HIDE
            else Toast.Visibility.SHOW
        }

        override fun draw(context: DrawContext, textRenderer: TextRenderer, startTime: Long) {
            NinePatchTexture.draw(GregUtils.id("gui-textures/entry"), OwoUIGraphics.of(context), 0, 0, width, height)

            var y = 7
            for (line in titleLines) { context.drawText(textRenderer, line, textX, y, 0xFFE66AFF.toInt(), false); y += 9 }
            y += 2
            for (line in descLines) { context.drawText(textRenderer, line, textX, y, 0xFFBFBFBF.toInt(), false); y += 9 }
        }
    }

    // TODO: find a way to allocate toast slots in a way that accomodates sizes
    fun notifyToast(title: String, desc: String) {
        MinecraftClient.getInstance().toastManager.add(
            AnnieToast(Text.literal(title).withColor(0xe66aff), Text.literal(desc).withColor(0xbfbfbf))
        )
    }
}
