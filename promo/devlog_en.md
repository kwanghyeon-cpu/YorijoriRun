# How a car game became a trail running game: the Yorijori Run dev story

> Draft for a blog post or a long Instagram caption. Replace or delete the ✍️ lines with your own stories.
> Drop the cards from `promo/instagram/en/dev_*.png` between sections.

On December 7, 2026, I submitted **Yorijori Run** for its full release on Google Play. It's a casual endless runner: two buttons, one lane at a time, along city trails. From the first commit to release took 18 days and 45 commits. Here's how it came together.

## 1. It started as my car game

I already had a racing game out, **Lane Dash**: a five-lane highway seen from behind the car, where you tap left or right to dodge traffic one lane at a time.

✍️ (why you decided to turn it into a new game)

On November 20, I cloned Lane Dash 3.0.5 into a new project. I kept the controls and the engine, and changed only **who runs, and where**.

| Lane Dash | Yorijori Run |
|---|---|
| Cars | Jogger, bicycle, inline skates, kickboard |
| Highway | Riverside trail |
| Fuel & fuel cans | Stamina & water bottles |
| Other cars | Cyclists, dog walkers, running crews, delivery scooters |
| Cones & barriers | Cones & potholes |

A trail has no lane markings, so those went; the road got new colors, stone curbs and park lamps. The working title was Path Dash, and it became Yorijori Run the same day. ("Yorijori" is Korean for weaving this way and that.) In case the name changes again, I also wrote a script that renames the package, classes, display name, save keys and leaderboard in one go.

Day one alone had 30 commits: new art, sounds, title screen, store assets, ads and leaderboard, all swapped in at once.

## 2. No more sliding paper dolls

A car can glide as a single picture and still look right. A person can't. A runner frozen mid-stride and sliding forward looks like a paper doll.

So the characters are animated in code at draw time:

- Running: a bounce on every step, a small squash on landing, a side-to-side sway
- Bicycle: a wobble in time with the pedals
- Kickboard: a push with the foot every so often
- Inline skates: a deep lean from side to side with alternating legs

Characters with moving legs also get **two frames**, swapped in time with their steps. The image AI often drew the same legs in both frames, so in those cases frame 2 is frame 1 with everything below the waist mirrored. For the running crew, each runner's legs are mirrored in place.

This is drawing only. Hitboxes don't move, so the screen comes alive without changing the rules.

Character #3 was originally a handcart. It was so wide that fitting it into one lane made it look tiny. It became a tall delivery cart, and finally inline skates.

## 3. Different strengths, one steady speed

Lane Dash speeds up over time, but a person on a trail getting faster and faster felt odd. So **the speed stays the same all run**, and difficulty comes only from how crowded the trail gets.

Instead, each character got a personality:

- Jogging: quick side steps and long-lasting stamina, but the slowest
- Bicycle: the fastest, so scores pile up, but heavy side steps
- Inline skates: 2× near-miss bonus, but stamina drains fast
- Kickboard: shields and magnets last longer, but water restores a little less

There's one leaderboard, so no character should run away with it. A dodging bot played each character to compare their results.

## 4. Easier on the eyes, and English

During closed testing, ✍️ (how the eye-strain feedback came in), so I slowed the passing road stripes, softened the sway and removed the speed lines.

On December 1, English arrived. The game follows the device or browser language: Korean if it's Korean, English otherwise. The English logo (YO·RI·JO·RI + RUN) was designed separately, and the store text and screenshots come in both languages.

## 5. From pixel art to animated 3D

It started in retro pixel art like Lane Dash. But this game is about people, and I thought players would care more if they could see faces.

On December 2, I **redrew everything in an animated-film 3D style**: characters, obstacles, character portraits, city backdrops, the title screen and the app icon. The art is made with Gemini, and one script handles background removal, edge cleanup, sizing and WebP conversion, so a new drawing goes into the game with a single command.

With the new proportions, each obstacle's drawn size was retuned so people look as tall as before. Hitboxes stayed the same.

The character select screen now shows each character's smiling front view instead of their back.

## 6. Hard, but never unfair

Feedback said it stayed too easy, so I reworked the difficulty twice:

- **Potholes now span two lanes.** They sit on the line between lanes and block both.
- Every new obstacle is **checked for a way through**, and for a pothole both blocked lanes are checked.
- Difficulty now rises quickly early on. Most runs end within one or two minutes, so the climb has to show inside that window.

Lanes blocked per second climb from 1.5 at about 20 seconds to 1.9 at one minute and 3.6 at a minute and a half. I tuned those numbers by running a look-ahead dodging bot and timing how long it survived. A sharp bot (0.1 s reaction) lasts close to two minutes; a human-like one (0.5 s) lasts about fifty seconds.

Bots aren't afraid of speed, though. So the speed itself I set by feel, playing it myself.

## 7. Bugs caught just before launch

After 1.1.0 went out, the character select cards showed **plain colored boxes** instead of faces. The release build strips unused resources, and the front-view pictures, loaded by name, looked unused, so they were stripped. Adding them to the keep list fixed it in 1.1.1.

The same update fixed the far end of curves tipping sideways near the horizon, by smoothly capping how far each road band can shift to a 45-degree slope.

And the Play Store feature graphic was being cropped at the sides when shown as a 16:9 card, so the logo and characters moved inside a 100px side margin.

## 8. Launch

On December 7, version 1.1.1 was submitted for production:

- 145 countries, 100% rollout from day one
- Korean and English
- Free, with a global leaderboard
- The same game runs on the web (the app and the web share the same engine numbers)

✍️ (one line on how it felt to press the release button)

## How it was made

This is a one-person game. I plan and decide; **Claude Code** helps write the code. The art was made with Gemini, the seven sound effects are chiptune clips synthesized by a script, and the icons come from Phosphor Icons (MIT) and Material Symbols via Iconify.

The biggest help from building with AI was not setting numbers by gut feeling. Every difficulty change was measured with the bot, and a test checks that the trail really does fill up minute by minute.

✍️ (what worked well, and what was hard, building with AI)

## What's next

Difficulty, new characters, new cities: I'd love to hear what you want.

- 📲 Search "Yorijori Run" on Google Play
- 🌐 Web: https://kwanghyeon-cpu.github.io/YorijoriRun/web/
