WHY SKELETONS FEAR DOGS — Fabric 1.21.11 Java recreation prototype

This is a genuine Fabric mod project, not a renamed .mcaddon file.

Current implemented behaviour:
- Wolves detect nearby skeletons (14-block range).
- Wolves select skeletons as targets.
- When close, wolves deal periodic damage with critical-hit/cloud particles and a growl.

Important limitations:
- This is NOT yet a full recreation of the Bedrock addon.
- The Bedrock addon's custom tall-dog model, grab/tear animation, blood effects, remains and gifts are not ported in this prototype.
- The original addon contains Bedrock geometry/animation JSON and JavaScript; those files cannot run in Fabric directly.
- Build with Java 21 and Gradle: `gradle build`.
- Output JAR will be in `build/libs/`.

Install the built JAR in:
E:\SKlauncher\instances\fabric-1-21-11\mods

Do not put the original .mcaddon or its converted archive in the mods folder.
