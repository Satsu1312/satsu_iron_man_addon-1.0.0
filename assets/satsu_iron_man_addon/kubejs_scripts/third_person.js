NetworkEvents.dataReceived("satsu_force_perspective", (event) => {
  const player = event.player;
  if (!player) return;

  player.persistentData.forced_perspective = Number(event.data.code || 0);
  player.persistentData.forced_perspective_timer = 3;
});

ClientEvents.tick((event) => {
  const player = event.player;
  if (!player) return;

  const timer = Number(player.persistentData.forced_perspective_timer || 0);

  if (timer > 0) {
    player.persistentData.forced_perspective_timer = timer - 1;
    const target = Number(player.persistentData.forced_perspective || 0);

    if (target === 1 || target === 2 || target === 3) {
      let mode = Client.options.getCameraType();
      let current = 0;
      if (mode == "first_person") current = 1;
      else if (mode == "third_person_back") current = 2;
      else if (mode == "third_person_front") current = 3;

      let saved = Number(player.persistentData.previous_camera || 0);
      if (saved !== 1 && saved !== 2 && saved !== 3) {
        player.persistentData.previous_camera = current;
      }

      if (current !== target) {
        if (target === 1) Client.options.setCameraType("first_person");
        else if (target === 2)
          Client.options.setCameraType("third_person_back");
        else if (target === 3)
          Client.options.setCameraType("third_person_front");
      }
    }
  } else {
    let prev = Number(player.persistentData.previous_camera || 0);
    if (prev === 1 || prev === 2 || prev === 3) {
      player.persistentData.previous_camera = 0;
      player.persistentData.forced_perspective = 0;
      if (prev === 1) Client.options.setCameraType("first_person");
      else if (prev === 2) Client.options.setCameraType("third_person_back");
      else if (prev === 3) Client.options.setCameraType("third_person_front");
    }
  }
});
