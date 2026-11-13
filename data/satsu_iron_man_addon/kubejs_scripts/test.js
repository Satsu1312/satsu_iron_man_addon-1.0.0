const SatsuHomingExplosionInteraction = Java.loadClass('net.minecraft.world.level.Level$ExplosionInteraction');

global.satsuHomingMissiles = global.satsuHomingMissiles || [];

function dist(ax, ay, az, bx, by, bz) {
    let dx = ax - bx, dy = ay - by, dz = az - bz;
    return Math.sqrt(dx * dx + dy * dy + dz * dz);
}

function around(level, x, y, z, r) {
    return level.getEntitiesWithin(AABB.of(x - r, y - r, z - r, x + r, y + r, z + r));
}

function centerY(e) {
    try { return e.y + e.bbHeight * 0.5; } catch (err) { return e.y + 0.8; }
}

// Valida si la entidad es un objetivo válido: excluye al dueño y a los soportes de armadura, pero permite jugadores y mobs
function isTarget(e, owner) {
    // Si es el dueño, o la entidad está muerta, se descarta al instante
    if (e === owner || !e.alive) return false;

    // Si es cualquier otro jugador, SÍ es un objetivo válido (permite PvP)
    if (e.isPlayer()) return true;

    // Para los mobs, mantiene tu lógica original de monstruos y entidades vivas sin soportes de armadura
    try { 
        return e.isMonster(); 
    } catch (err) { 
        return e.living && e.type != 'minecraft:armor_stand'; 
    }
}

global.findTargets = function(player, range, maxTargets) {
    let found = [];
    let nearby = around(player.level, player.x, player.y, player.z, range);
    for (let e of nearby) {
        if (isTarget(e, player)) {
            let d = dist(e.x, e.y, e.z, player.x, player.y, player.z);
            if (d <= range) found.push({ entity: e, d: d });
        }
    }
    found.sort((a, b) => a.d - b.d);
    return found.slice(0, maxTargets).map(f => f.entity);
};

function nearestTarget(missile) {
    let best = null;
    let bestDist = 20;
    let nearby = around(missile.entity.level, missile.entity.x, missile.entity.y, missile.entity.z, 20);
    for (let e of nearby) {
        if (isTarget(e, missile.owner)) {
            let d = dist(e.x, e.y, e.z, missile.entity.x, missile.entity.y, missile.entity.z);
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
    }
    return best;
}

function removeEntity(e) {
    try { e.discard(); } catch (err) { try { e.kill(); } catch (err2) {} }
}

function hurt(t, amount) {
    try { t.attack(amount); } catch (err) { t.setHealth(Math.max(0, t.health - amount)); }
}

function directHit(m) {
    let best = null;
    let bestD = 2.5;
    let nearby = around(m.entity.level, m.x, m.y, m.z, 2.5);
    for (let t of nearby) {
        if (isTarget(t, m.owner)) {
            let d = dist(t.x, centerY(t), t.z, m.x, m.y, m.z);
            if (d < bestD) {
                bestD = d;
                best = t;
            }
        }
    }
    if (best) {
        if (m.stackHits) { try { best.invulnerableTime = 0; } catch (err) {} }
        hurt(best, m.directDamage);
        if (m.stackHits) { try { best.invulnerableTime = 0; } catch (err) {} }
    }
}

function detonate(m) {
    let e = m.entity;
    directHit(m);
    let exploded = false;
    if (m.realExplosion) {
        try {
            let interaction = m.explosionBreaksBlocks ? SatsuHomingExplosionInteraction.BLOCK : SatsuHomingExplosionInteraction.NONE;
            e.level.explode(m.owner, m.x, m.y, m.z, m.explosionStrength, m.explosionFire, interaction);
            exploded = true;
        } catch (err) {}
    }
    if (!exploded) {
        let nearby = around(e.level, m.x, m.y, m.z, m.blastRadius);
        for (let t of nearby) {
            if (isTarget(t, m.owner)) {
                hurt(t, m.splashDamage);
            }
        }
    }
    if (e.alive) removeEntity(e);
}

ServerEvents.tick(event => {
    let list = global.satsuHomingMissiles;
    for (let i = list.length - 1; i >= 0; i--) {
        let m = list[i];
        try {
            let e = m.entity;

            if (!e.alive || m.age > m.life) {
                detonate(m);
                list.splice(i, 1);
                continue;
            }

            m.age++;
            m.x = e.x; m.y = e.y; m.z = e.z;

            if (m.age >= m.launchTicks) {
                if (!m.target || !m.target.alive) m.target = nearestTarget(m);

                if (m.target) {
                    let dx = m.target.x - e.x;
                    let dy = centerY(m.target) - e.y;
                    let dz = m.target.z - e.z;
                    let len = Math.sqrt(dx * dx + dy * dy + dz * dz) || 1;

                    if (len < 1.5) {
                        detonate(m);
                        list.splice(i, 1);
                        continue;
                    }

                    m.vx += (dx / len * m.speed - m.vx) * m.turn;
                    m.vy += (dy / len * m.speed - m.vy) * m.turn;
                    m.vz += (dz / len * m.speed - m.vz) * m.turn;
                }
            }

            e.setMotion(m.vx, m.vy, m.vz);
            try { e.hurtMarked = true; } catch (err) {}

            if (m.trailParticle && m.trailParticle.trim() !== "") {
                e.level.runCommandSilent(
                    'particle ' + m.trailParticle + ' ' + e.x + ' ' + e.y + ' ' + e.z + ' 0 0 0 0 1 force'
                );
            }

        } catch (err) {
            list.splice(i, 1);
        }
    }
});