StartupEvents.registry("palladium:abilities", (event) => {
  event
    .create("satsu_iron_man_addon:homing_shoulder_missiles")
    .icon(palladium.createItemIcon("minecraft:firework_rocket"))
    .documentationDescription(
      "Fires configurable homing micro-missiles from shoulder offsets.",
    )
    // Propiedades de Proyectil y Offset
    .addProperty(
      "entity_type",
      "string",
      "minecraft:snowball",
      "The entity ID for the projectile",
    )
    .addProperty(
      "entity_data",
      "compound_tag",
      null,
      "NBT data for the projectile entity",
    )
    .addProperty(
      "missiles_count",
      "integer",
      24,
      "Number of missiles fired per volley",
    )
    .addProperty(
      "yaw_offset",
      "float",
      25.0,
      "Yaw offset for shoulder separation",
    )
    .addProperty("pitch_offset", "float", -5.0, "Pitch offset")
    .addProperty("yaw_inaccuracy", "float", 4.0, "Yaw inaccuracy")
    .addProperty("pitch_inaccuracy", "float", 4.0, "Pitch inaccuracy")

    // Propiedad de Apariencia (Partícula de rastro)
    .addProperty(
      "trail_particle",
      "string",
      "minecraft:flame",
      "The particle to show along the missile path",
    )

    // Propiedades de Homing y Combate (Sin cooldown en KubeJS)
    .addProperty("range", "float", 40.0, "Target search range")
    .addProperty(
      "max_targets",
      "integer",
      10,
      "Max targets to split missiles across",
    )
    .addProperty("speed", "float", 2.75, "Speed of the missile")
    .addProperty("turn", "float", 0.3, "Steering turn rate")
    .addProperty("direct_damage", "float", 25.0, "Direct damage on impact")
    .addProperty("splash_damage", "float", 8.0, "Splash damage")
    .addProperty("blast_radius", "float", 2.5, "Blast radius")
    .addProperty(
      "launch_ticks",
      "integer",
      6,
      "Ticks flying upward before homing",
    )
    .addProperty("life", "integer", 140, "Max lifetime ticks")

    // Propiedades de Explosión
    .addProperty(
      "real_explosion",
      "boolean",
      true,
      "Use real Minecraft explosion",
    )
    .addProperty("explosion_strength", "float", 0.85, "Explosion strength")
    .addProperty(
      "explosion_breaks_blocks",
      "boolean",
      true,
      "Explosion breaks blocks",
    )
    .addProperty("explosion_fire", "boolean", false, "Explosion sets fire")

    .tick((entity, entry, holder, enabled) => {
      if (!enabled || !entity.isPlayer()) return;

      let range = entry.getPropertyByName("range");
      let maxTargets = entry.getPropertyByName("max_targets");
      let targets = global.findTargets(entity, range, maxTargets);
      if (targets.length === 0) return;

      let TYPE = entry.getPropertyByName("entity_type");
      let NBT = entry.getPropertyByName("entity_data");
      let COUNT = entry.getPropertyByName("missiles_count");
      let SPEED = entry.getPropertyByName("speed");
      let TURN = entry.getPropertyByName("turn");
      let LAUNCH_TICKS = entry.getPropertyByName("launch_ticks");
      let LIFE = entry.getPropertyByName("life");

      let TRAIL_PARTICLE = entry.getPropertyByName("trail_particle");

      let DIRECT_DMG = entry.getPropertyByName("direct_damage");
      let SPLASH_DMG = entry.getPropertyByName("splash_damage");
      let BLAST_RAD = entry.getPropertyByName("blast_radius");
      let REAL_EXP = entry.getPropertyByName("real_explosion");
      let EXP_STR = entry.getPropertyByName("explosion_strength");
      let EXP_BREAKS = entry.getPropertyByName("explosion_breaks_blocks");
      let EXP_FIRE = entry.getPropertyByName("explosion_fire");

      const YAW_OFFSET = entry.getPropertyByName("yaw_offset");
      const PITCH_OFFSET = entry.getPropertyByName("pitch_offset");
      const YAW_INACC = entry.getPropertyByName("yaw_inaccuracy");
      const PITCH_INACC = entry.getPropertyByName("pitch_inaccuracy");

      let level = entity.level;

      for (let i = 0; i < COUNT; i++) {
        let sideYawOffset = i % 2 === 0 ? YAW_OFFSET : -YAW_OFFSET;

        let calcYawInacc = Math.random() * 2 * YAW_INACC - YAW_INACC;
        let calcPitchInacc = Math.random() * 2 * PITCH_INACC - PITCH_INACC;

        let projectile = level.createEntity(TYPE);

        if (NBT != null) {
          projectile.mergeNbt(NBT);
        } else {
          try {
            projectile.mergeNbt({
              NoGravity: 1,
              Item: {
                id: "satsu_iron_man_addon:homing_micro_missile",
                Count: 1,
              },
            });
          } catch (err) {}
        }

        var yaw = -toRadians(entity.getYaw() + sideYawOffset + calcYawInacc);
        var pitch = -toRadians(
          entity.getPitch() + PITCH_OFFSET + calcPitchInacc,
        );

        var x = entity.x + Math.cos(pitch) * Math.sin(yaw);
        var y = entity.y + entity.getEyeHeight() * 0.85 + Math.sin(pitch);
        var z = entity.z + Math.cos(pitch) * Math.cos(yaw);

        projectile.setPos(x, y, z);

        let vx = (Math.random() - 0.5) * 0.8;
        let vy = 0.5 + Math.random() * 0.3;
        let vz = (Math.random() - 0.5) * 0.8;

        projectile.setMotion(vx, vy, vz);
        projectile.setOwner(entity);
        projectile.spawn();

        global.satsuHomingMissiles.push({
          entity: projectile,
          owner: entity,
          target: targets[i % targets.length],
          age: 0,
          x: projectile.x,
          y: projectile.y,
          z: projectile.z,
          vx: vx,
          vy: vy,
          vz: vz,
          speed: SPEED,
          turn: TURN,
          launchTicks: LAUNCH_TICKS,
          life: LIFE,
          trailParticle: TRAIL_PARTICLE,
          directDamage: DIRECT_DMG,
          stackHits: true,
          splashDamage: SPLASH_DMG,
          blastRadius: BLAST_RAD,
          realExplosion: REAL_EXP,
          explosionStrength: EXP_STR,
          explosionBreaksBlocks: EXP_BREAKS,
          explosionFire: EXP_FIRE,
        });
      }
    });
});

function toRadians(degrees) {
  return (degrees * Math.PI) / 180;
}
