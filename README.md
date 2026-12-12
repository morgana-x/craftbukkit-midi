# b1.7.3 CB 1060 Midi player

Adds the midi box as well as some midi playing utilities


midi files go in `plugins/MidiPlayer/midi` (supports sub folder navigation)

config `plugins/MidiPlayer/config.yml`

Adds permission `MidiAdmin` required to use midi commands below
- `playmidi`
- `reloadmidi` (config)

Adds permission `MidiUpload` required to use midi commands below (Operator+ by default)
- `listmidi` (only affects user's folder)
- `deletemidi` (only affects user's folder)
- `uploadmidi` (only affects user's folder)


## How to use
Right click a noteblock with a diamond (or whatever item you've configured in config.yml) to create a MidiBox (tm)

Midiboxes save over restarts etc and are simply tracked by top line of the sign being an  identifier, and attached impossibly to a noteblock (creating signs with the identifier is restricted)

Right click the sign to move the cursor, Left click to select


## Upload stuff
See config.yml for domain whitelisting, limits and restrictions etc

Only ranks with the MidiUpload permission can upload / delete midi files

Each user that uploads gets their own folder in midi/uploads/X