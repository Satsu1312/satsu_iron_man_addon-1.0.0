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
      if (!enabled || !entity.isPlayer() || entity.level.isClientSide()) return;

      let p = String(entry.getPropertyByName("perspective")).toLowerCase();
      let code = 2; // third_person_back por defecto
      if (p === "first_person") code = 1;
      else if (p === "third_person_front") code = 3;

      entity.sendData("satsu_force_perspective", { code: code });
    });
});