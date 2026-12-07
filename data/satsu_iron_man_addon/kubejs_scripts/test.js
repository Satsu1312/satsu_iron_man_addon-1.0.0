global.satsuHomingMissiles = global.satsuHomingMissiles || [];

function distSq(ax, ay, az, bx, by, bz) {
  let dx = ax - bx,
    dy = ay - by,
    dz = az - bz;
  return dx * dx + dy * dy + dz * dz;
}

function around(level, x, y, z, r) {
  return level.getEntitiesWithin(
    AABB.of(x - r, y - r, z - r, x + r, y + r, z + r),
  );
}

function centerY(e) {
  try {
    return e.y + e.bbHeight * 0.5;
  } catch (err) {
    return e.y + 0.8;
  }
}

function isTarget(e, owner) {
  if (!e || e === owner || !e.alive) return false;

  let type = "" + e.type;
  if (type.includes("item") || type.includes("experience_orb")) {
    return false;
  }

  if (e.isPlayer()) return true;

  try {
    return e.isMonster();
  } catch (err) {
    return e.living && e.type != "minecraft:armor_stand";
  }
}

global.findTargets = function (player, range, maxTargets) {
  let rSq = range * range;
  let found = [];
  let nearby = around(player.level, player.x, player.y, player.z, range);

  for (let i = 0; i < nearby.length; i++) {
    let e = nearby[i];
    if (!isTarget(e, player)) continue;
    let d2 = distSq(e.x, e.y, e.z, player.x, player.y, player.z);
    if (d2 <= rSq) found.push({ entity: e, d2: d2 });
  }

  found.sort((a, b) => a.d2 - b.d2);
  let limit = Math.min(maxTargets, found.length);
  let result = [];
  for (let i = 0; i < limit; i++) {
    result.push(found[i].entity);
  }
  return result;
};

function nearestTarget(missile) {
  let e = missile.entity;
  let best = null;
  let bestDistSq = 400;
  let nearby = around(e.level, e.x, e.y, e.z, 20);

  for (let i = 0; i < nearby.length; i++) {
    let candidate = nearby[i];
    if (!isTarget(candidate, missile.owner)) continue;
    let d2 = distSq(candidate.x, candidate.y, candidate.z, e.x, e.y, e.z);
    if (d2 < bestDistSq) {
      bestDistSq = d2;
      best = candidate;
    }
  }
  return best;
}

function removeEntity(e) {
  if (!e) return;
  try {
    e.discard();
  } catch (err) {
    try {
      e.kill();
    } catch (err2) {}
  }
}

function hurt(t, amount) {
  try {
    t.attack(amount);
  } catch (err) {
    t.setHealth(Math.max(0, t.health - amount));
  }
}

function isProtectedBlock(id) {
  return (
    id === "minecraft:air" ||
    id === "minecraft:cave_air" ||
    id === "minecraft:void_air" ||
    id === "minecraft:bedrock" ||
    id === "minecraft:barrier" ||
    id === "minecraft:command_block" ||
    id === "minecraft:chain_command_block" ||
    id === "minecraft:repeating_command_block" ||
    id === "minecraft:structure_block" ||
    id === "minecraft:structure_void" ||
    id === "minecraft:light" ||
    id === "minecraft:jigsaw" ||
    id === "minecraft:end_portal" ||
    id === "minecraft:end_portal_frame" ||
    id === "minecraft:end_gateway" ||
    id === "minecraft:nether_portal"
  );
}

function destroyBlocksInRadius(level, cx, cy, cz, radius, dropItems) {
  if (!level || radius <= 0) return;

  let r = Math.ceil(radius);
  let rSq = radius * radius;
  let baseX = Math.floor(cx);
  let baseY = Math.floor(cy);
  let baseZ = Math.floor(cz);

  for (let x = -r; x <= r; x++) {
    let x2 = x * x;
    if (x2 > rSq) continue;

    for (let y = -r; y <= r; y++) {
      let xy2 = x2 + y * y;
      if (xy2 > rSq) continue;

      for (let z = -r; z <= r; z++) {
        if (xy2 + z * z > rSq) continue;

        let bx = baseX + x;
        let by = baseY + y;
        let bz = baseZ + z;

        try {
          let block = level.getBlock(bx, by, bz);
          if (!block) continue;

          let id = "" + block.getId();
          if (isProtectedBlock(id)) continue;

          if (dropItems) {
            try {
              block.popItemFromFace(block.item, "up");
            } catch (errDrop) {}
          }
          block.set("minecraft:air");
        } catch (err) {}
      }
    }
  }
}

function detonate(m) {
  let e = m.entity;
  let level = e ? e.level : null;
  if (!level) return;

  let dxPos = m.x;
  let dyPos = m.y;
  let dzPos = m.z;
  let strength = Number(m.explosionStrength) || 0;

  if (m.directDamage > 0) {
    let nearbyDirect = around(level, dxPos, dyPos, dzPos, 2.5);
    for (let i = 0; i < nearbyDirect.length; i++) {
      let t = nearbyDirect[i];
      if (!isTarget(t, m.owner)) continue;
      let d2 = distSq(t.x, centerY(t), t.z, dxPos, dyPos, dzPos);
      if (d2 <= 6.25) {
        try {
          t.invulnerableTime = 0;
        } catch (err) {}
        hurt(t, m.directDamage);
        try {
          t.invulnerableTime = 0;
        } catch (err) {}
        break;
      }
    }
  }

  if (m.realExplosion && strength > 0) {
    let blastRadius = Math.max(1.5, strength * 2.5);
    let blastRadiusSq = blastRadius * blastRadius;
    let nearbyArea = around(level, dxPos, dyPos, dzPos, blastRadius);

    for (let i = 0; i < nearbyArea.length; i++) {
      let t = nearbyArea[i];
      if (!isTarget(t, m.owner)) continue;
      let d2 = distSq(t.x, centerY(t), t.z, dxPos, dyPos, dzPos);
      if (d2 <= blastRadiusSq) {
        let falloff = 1 - Math.sqrt(d2) / blastRadius;
        let areaDamage = Math.max(0.5, strength * 3.0 * falloff);
        try {
          t.invulnerableTime = 0;
        } catch (err) {}
        hurt(t, areaDamage);
        try {
          t.invulnerableTime = 0;
        } catch (err) {}
      }
    }
  }

  if (m.explosionBreaksBlocks && strength > 0) {
    let blockRadius = Math.max(0.75, strength * 1.6);
    destroyBlocksInRadius(level, dxPos, dyPos, dzPos, blockRadius, true);
  }

  if (e && e.alive) removeEntity(e);
}

ServerEvents.tick((event) => {
  let list = global.satsuHomingMissiles;
  if (!list || list.length === 0) return;

  for (let i = list.length - 1; i >= 0; i--) {
    let m = list[i];
    try {
      let e = m.entity;
      if (!e) {
        list.splice(i, 1);
        continue;
      }

      if (e.alive) {
        m.x = e.x;
        m.y = e.y;
        m.z = e.z;
      }

      if (!e.alive || m.age >= m.life) {
        detonate(m);
        list.splice(i, 1);
        continue;
      }

      m.age++;

      if (m.age >= m.launchTicks) {
        if (!m.target || !m.target.alive) {
          m.target = nearestTarget(m);
        }

        if (m.target) {
          let dx = m.target.x - e.x;
          let dy = centerY(m.target) - e.y;
          let dz = m.target.z - e.z;
          let lenSq = dx * dx + dy * dy + dz * dz;

          let distOwnerSq = m.owner
            ? distSq(m.owner.x, centerY(m.owner), m.owner.z, e.x, e.y, e.z)
            : 999;

          if (lenSq < 2.25 && (distOwnerSq > 4.0 || m.age > m.launchTicks + 8)) {
            detonate(m);
            list.splice(i, 1);
            continue;
          }

          let invLen = 1 / Math.sqrt(lenSq);
          let desiredVx = dx * invLen * m.speed;
          let desiredVy = dy * invLen * m.speed;
          let desiredVz = dz * invLen * m.speed;

          m.vx += (desiredVx - m.vx) * m.turn;
          m.vy += (desiredVy - m.vy) * m.turn;
          m.vz += (desiredVz - m.vz) * m.turn;
        }
      }

      e.setMotion(m.vx, m.vy, m.vz);
      try {
        e.hurtMarked = true;
      } catch (err) {}

      if (m.trailParticle && m.trailParticle.trim() !== "") {
        e.level.runCommandSilent(
          "particle " +
            m.trailParticle +
            " " +
            e.x.toFixed(2) +
            " " +
            e.y.toFixed(2) +
            " " +
            e.z.toFixed(2) +
            " 0 0 0 0 1 force",
        );
      }
    } catch (err) {
      list.splice(i, 1);
    }
  }
});