# PayFX — Minecraft Java 26.3 (Fabric)

PayFX is a **client-side** payment notification prototype for Minecraft Java 26.3. It listens to server chat/system messages and shows a small animated HUD card when a payment-like message matches one of its built-in patterns.

## Target
- Minecraft Java: `26.3`
- Mod loader: Fabric
- Java toolchain: 25
- Fabric Loader: `0.20.1`
- Fabric API: `0.165.0+26.3`
- Intended test server: `Restcraft SMP`

## Important compatibility note
The server name alone is not enough to guarantee recognition. PayFX currently recognizes common English formats such as:
- `You received $500 from Steve`
- `Steve paid you $500`
- `Steve sent you $500`

If Restcraft SMP uses another message, the animation will not trigger until its exact payment notification format is added to `PAYMENT_PATTERNS` in `PayFxClient.java`. Please copy the exact message shown in chat after a test payment (hide private details) so the parser can be adjusted. PayFX does not send payments or change server balances; it only displays a visual notification after a matching message.

## Build on GitHub from a phone
1. Create a new **public or private** GitHub repository named `PayFX`.
2. Extract this ZIP on your phone.
3. Upload the **contents** of the `payfx` folder to the repository root (the `.github` folder must also be uploaded).
4. Open the repository's **Actions** tab.
5. Select **Build PayFX** and tap **Run workflow**. A push to `main` also starts a build automatically.
6. Open the completed workflow run, scroll to **Artifacts**, and download `PayFX-Minecraft-26.3`.
7. Extract the artifact ZIP; the mod JAR is inside `build/libs` (the artifact itself contains the built JAR).

## Install
- Use Minecraft Java `26.3` with Fabric Loader.
- Install Fabric API `0.165.0+26.3` in the same instance.
- Put `payfx-1.0.0.jar` in the instance's `mods` folder.
- Join Restcraft SMP and test receiving a payment.

## Current limitations
- This is an initial source package; it has not yet been compiled or tested against Restcraft SMP in this environment.
- It does not require installation on the server because it is client-side.
- The exact Restcraft SMP payment message is needed to guarantee the correct sender/amount extraction.
