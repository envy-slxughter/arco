# Arco 2.0.6.1

![Arco 2.0](https://raw.githubusercontent.com/shteeeb/Dial/main/docs/release-banners/arco-2.0.0.webp)

This update fixes Spotify playlists with songs that do not open.

## Fixes
- **Spotify playlists:** Arco sent too many searches to YouTube Music, and YouTube refused them. Arco then showed songs as not found, and you could not play them.
- Arco now remembers the songs that it found. It does not search for them again each time you open the playlist.
- Arco now searches more slowly. The first time you open a long playlist, it can take some minutes to find all the songs. You can tap a song at any time to play it.
- When YouTube refuses a search, Arco waits and tries again.
- If a song still has no answer, tap it. Arco then looks for that song again and plays it.
- When a song is not on YouTube Music, a tap now tells you.
- Play and Shuffle on a Spotify playlist now start with a song that Arco can play.
