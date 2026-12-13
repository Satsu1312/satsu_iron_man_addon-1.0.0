let forcedPerspective = 0;
let previousCamera = 0;

NetworkEvents.dataReceived("satsu_force_perspective", (event) => {
  forcedPerspective = Number(event.data.code || 0);
});

ClientEvents.tick((event) => {
  if (forcedPerspective === 0) {
    if (previousCamera !== 0) {
      let prev = previousCamera;
      previousCamera = 0;
      if (prev === 1) Client.options.setCameraType("first_person");
      else if (prev === 2) Client.options.setCameraType("third_person_back");
      else if (prev === 3) Client.options.setCameraType("third_person_front");
    }
    return;
  }

  let mode = Client.options.getCameraType();
  let current = 0;
  if (mode == "first_person") current = 1;
  else if (mode == "third_person_back") current = 2;
  else if (mode == "third_person_front") current = 3;

  if (previousCamera === 0) {
    previousCamera = current;
  }

  if (current !== forcedPerspective) {
    if (forcedPerspective === 1) Client.options.setCameraType("first_person");
    else if (forcedPerspective === 2) Client.options.setCameraType("third_person_back");
    else if (forcedPerspective === 3) Client.options.setCameraType("third_person_front");
  }
});