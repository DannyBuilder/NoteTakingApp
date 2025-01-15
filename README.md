# CSEP Project Team 60
## How to run
To run the template project from the command line, you either need to have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven wrapper (`mvnw`). You can then execute

	mvn clean install

to package and install the artifacts for the three subprojects. Afterwards, you can run ...

	cd server
	mvn spring-boot:run

to start the server or ...

	cd client
	mvn javafx:run

to run the client. Please note that the server needs to be running, before you can start the client.

Once this is working, you can try importing the project into your favorite IDE.

# FULL APP TUTORIAL

## Markdown Basics

All of the notes have markdown. To use the features:

### Italics
To italicize text, wrap it in single asterisks (*)
*This is italicized text.*

### Bold
To bold text, wrap it in double asterisks (**)
**This is bold text.**

### Headers
Use # followed by a space to create headers. 
Add more # for smaller headers:
# Header 1 
## Header 2 
### Header 3

### Tags
Use # to create tags in your notes. 
Example: #Important or #Todo

### Note Links
Use double square brackets [[NoteName]] to refer to another note. 
Example: [[MeetingNotes]] will create a link to the note titled "MeetingNotes".

---

## Keybord Shortcuts

The app is fully navigatable using only the Keybord. For full navigations the user must use the arrows ←↑↓→.
If he wants to press a button or open a dropdown menu the user can do that by pressing ENTER ↵.

Here are the shortcuts for fast navigation:
- ESC puts focus on the search bar
- C puts focus on the collection dropdown menu
- = or + create a new note/collection (depending on the scene you are currently on)
- DELETE (␡ button not backspace) deletes the selected note/collection (depending on the scene you are currently on)
- CTRL + Z undoes the last operation

## BUTTONS TUTORIAL

### Note Scene
- 📝 creates a new note called Untilted Note + an index if there is a note with the same Note
- 🗑 Deletes the selected note
- ⮝ Moves the selected note a position up (to prioritize more important notes)
- ⮟ Moves the selected note a position down (to move notes which are not that important to the bottom)
- ⎌ Opens a popup with all of the last operations. Double clicking on an ottion will undo it
- ⮫ Opens a scene with all of the collections. Double clicking a collection will move the selected note to the selected collection
- 📎 Lets you attach files
- 🎨 Lets you change the color layout of the file

- Double clicking on a note allows you to rename it

### Collections scene
- +Adds a new collection
- -Deletes the seelected collection
- Save - saves changes 

## How to start/create new servers

- To start more that one server you have to create another configuration in intelij. 
- Every configuration should include the port specified in the form of -Dserver.port=8080 and the profile name which should be equal to the name from properties file. ex server1, server2, server3

- To create a new server add it to the main cofig file an create a new configuration following the format of the already created ones.
For every server the new configuration is needed: like application-server1.properties: the file should include the port and the name of the server in the configuration file

