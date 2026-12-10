# b1.7.3 CB 1060 Midi player

Adds the midi box as well as some midi playing utilities


midi files go in `plugins/MidiPlayer/midi` (supports sub folder navigation)

config `plugins/MidiPlayer/config.yml`

Adds permission `MidiAdmin` required to use midi commands below
- `playmidi`
- `listmidi`
- `reloadmidi` (config)


## How to use
Right click a noteblock with a diamond (or whatever item you've configured in config.yml) to create a MidiBox (tm)

Midiboxes save over restarts etc and are simply tracked by top line of the sign being an  identifier, and attached impossibly to a noteblock (creating signs with the identifier is restricted)

Right click the sign to move the cursor, Left click to select
