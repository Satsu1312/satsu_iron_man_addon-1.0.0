//Made by Codecreality
const playerCameraState = {};

StartupEvents.registry("palladium:abilities", (event) => {
  event
    .create("satsu_iron_man_addon:force_perspective")
    .icon(palladium.createItemIcon("minecraft:ender_eye"))
    .documentationDescription("Force camera perspective while active")
    .addProperty(
      "perspective",
      "string",
      "third_person_back",
      "third_person_back, third_person_front or first_person"
    )
    .tick((entity, entry, holder, enabled) => {
      if (!entity.isPlayer() || entity.level.isClientSide()) return;

      const playerKey = String(entity.uuid);
      let state = playerCameraState[playerKey];
      if (!state) {
        state = { entries: [], lastSent: 0, offTicks: 0 };
        playerCameraState[playerKey] = state;
      }

      let idx = -1;
      for (let i = 0; i < state.entries.length; i++) {
        if (state.entries[i].entry === entry) {
          idx = i;
          break;
        }
      }

      if (enabled) {
        let p = String(entry.getPropertyByName("perspective")).toLowerCase();
        let code = 2;
        if (p === "first_person") code = 1;
        else if (p === "third_person_front") code = 3;

        if (idx === -1) {
          state.entries.push({ entry: entry, code: code });
        } else {
          state.entries[idx].code = code;
        }
      } else if (idx !== -1) {
        state.entries.splice(idx, 1);
      }

      if (state.entries.length > 0) {
        state.offTicks = 0;
        let desiredCode = state.entries[0].code;
        if (desiredCode !== state.lastSent) {
          state.lastSent = desiredCode;
          entity.sendData("satsu_force_perspective", { code: desiredCode });
        }
      } else if (state.lastSent !== 0) {
        state.offTicks++;
        if (state.offTicks >= 6) {
          state.lastSent = 0;
          state.offTicks = 0;
          entity.sendData("satsu_force_perspective", { code: 0 });
        }
      }
    });
});