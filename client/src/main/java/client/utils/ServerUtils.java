/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import static commons.ServerItem.restTemplate;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.net.ConnectException;

import commons.*;
import javafx.collections.ObservableList;
import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import org.slf4j.Logger;
import org.springframework.http.*;
import org.springframework.util.MultiValueMap;

public class ServerUtils {

private static final String SERVER = "http://localhost:8080/";

public void saveNoteToDatabase(String currentPortNumber, Note selectedNote) {
	if (selectedNote == null) {
		System.out.println("No note selected, skipping save operation.");
		return; // Prevent further execution
	}
	String dataBase = "http://localhost:"+currentPortNumber+"/notes";
	restTemplate.postForObject(dataBase, selectedNote, Void.class);
}

	public Note[] getNotesFromCollectionDatabase(String currentPortNumber, Collection currentCollection) {
		String database = "http://localhost:"+currentPortNumber+"/collections" + "/" + currentCollection.getId() + "/notes";
		return restTemplate.getForObject(database, Note[].class);
	}

	public Collection[] getAllCollection(String currentPortNumber) {
		if (currentPortNumber != null){
			String dataBase = "http://localhost:"+currentPortNumber+"/collections";
			return restTemplate.getForObject(dataBase, Collection[].class);
		} else {
			String dataBase = "http://localhost:8080/collections";
			return restTemplate.getForObject(dataBase, Collection[].class);
		}
	}

	public Note[] getNotesDB(String currentPortNumber) {
		String dataBase = "http://localhost:"+currentPortNumber+"/notes";
		return restTemplate.getForObject(dataBase, Note[].class);
	}

	public Note[] getNotesCollection(String currentPortNumber, Collection currentCollection) {
		String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + currentCollection.getId() + "/notes";
		if (currentCollection != null && currentCollection.getId() > 0){
			return restTemplate.getForObject(dataBase, Note[].class);
		}
		System.out.println("NAME: " + currentCollection.getName());
		return getNotesDB(currentPortNumber);
	}

	public Quote addQuote(Quote quote) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/quotes") //
				.request(APPLICATION_JSON) //
				.post(Entity.entity(quote, APPLICATION_JSON), Quote.class);
	}

	public boolean isServerAvailable() {
		try {
			ClientBuilder.newClient(new ClientConfig()) //
					.target(SERVER) //
					.request(APPLICATION_JSON) //
					.get();
		} catch (ProcessingException e) {
			if (e.getCause() instanceof ConnectException) {
				return false;
			}
		}
		return true;
	}



	public EmbeddedFile getFileById(Long id, String currentCollection) {
		try {
			String url = "http://localhost:"+currentCollection +"/files/" + id;
			return restTemplate.getForObject(url, EmbeddedFile.class); // Fetch metadata
		} catch (Exception e) {
			System.err.println("Failed to fetch file with ID: " + id);
			return null;
		}
	}

	public void moveFileToAnotherNote(Long fileId, Long targetNoteId, String currentPort) {
		String url = String.format("http://localhost:%s/files/%d/move/%d", currentPort, fileId, targetNoteId);
		restTemplate.put(url, null);
	}

	public void updateNote(String currentPortNumber, Note targetNote) {
		String url = String.format("http://localhost:%s/notes/%d", currentPortNumber, targetNote.getId());
		restTemplate.put(url, targetNote);
	}

	public void deleteNote(long id, String currentPortNumber, Collection currentCollection, Logger logger) {
		String dataBaseNoteDelete = "http://localhost:" + currentPortNumber + "/collections/" + currentCollection.getId() + "/notes/" + id;
		String database = "http://localhost:" + currentPortNumber + "/notes/" + id;
		try {
			restTemplate.delete(dataBaseNoteDelete);
			restTemplate.delete(database);
			System.out.println("Successfully deleted note with ID: " + id);
			String database2 = "http://localhost:" +currentPortNumber + "/undo/note/" + id;
			restTemplate.delete(database2, Void.class);
		} catch (Exception e) {
			logger.error("Failed to delete note");
		}
	}

	public Note getNoteById(Long id, String currentPortNumber) {
		try {
			String url = "http://localhost:" + currentPortNumber + "/notes/" + id;
			return restTemplate.getForObject(url, Note.class);
		} catch (Exception e) {
			System.err.println("Failed to fetch note with ID: " + id);
			return null;
		}
	}

	public void updateNoteInDatabase(Note note, String currentPortNumber, Logger logger) {
		String dataBase = "http://localhost:" + currentPortNumber + "/notes";
		try {
			restTemplate.postForObject(dataBase, note, Void.class);
			System.out.println("Updated note with ID: " + note.getId());

		} catch (Exception e) {
			logger.error("Failed to update note with ID: {}", note.getId(), e);
		}
	}

	public void handleMovingNote(String currentPortNumber, Collection currentCollection, Note selectedNote, Collection selectedCollection) {
		String dataBaseDel = "http://localhost:" + currentPortNumber + "/collections/" +
				currentCollection.getId() + "/notes/" +
				selectedCollection.getId();
		String dataBasePost = "http://localhost:" + currentPortNumber + "/collections/" +
				selectedCollection.getId() + "/notes/" +
				selectedNote.getId();
		restTemplate.delete(dataBaseDel);
		restTemplate.postForObject(dataBasePost, selectedNote,
				Void.class);
	}

	public void updatePosition(String currentPortNumber, ObservableList<Note> items) {
		String dataBaseUrl = "http://localhost:" + currentPortNumber + "/notes";
		ObservableList<Note> notes =items;
		for (int i = 0; i < notes.size(); i++) {
			notes.get(i).setPosition(i);
			restTemplate.put(dataBaseUrl + "/" + notes.get(i).getId(), notes.get(i));
		}
	}

	public void createDefault(Collection defaultCollection, String currentPortNumber) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<Collection> requestEntity = new HttpEntity<>(defaultCollection, headers);

		String database = "http://localhost:" + currentPortNumber + "/collections";
		restTemplate.postForObject(database, requestEntity, Void.class);
	}

	public void startEdit(UndoItem undoAction, String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber +"/undo";
		restTemplate.postForObject(database2, undoAction, Void.class);
	}

	public void resolveMove(String currentPortNumber, Note selected, long collectionId) {
		String dataBase3 = "http://localhost:"+ currentPortNumber +"/collections/Note/" + selected.getId();
		String dataBaseDel = "http://localhost:" + currentPortNumber + "/collections/" +
				restTemplate.getForObject(dataBase3, Long.class) + "/notes/" +
				selected.getId();
		String dataBasePost = "http://localhost:" + currentPortNumber+ "/collections/" +
				collectionId + "/notes/" +
				selected.getId();
		restTemplate.delete(dataBaseDel);
		restTemplate.postForObject(dataBasePost, selected,
				Void.class);
	}

	public UndoItem[] getUndoActions(String currentPortNumber) {
		String dataBase = "http://localhost:"+currentPortNumber+"/undo";
		return restTemplate.getForObject(dataBase, UndoItem[].class);
	}

	public void deleteFile(String currentPortNumber) {
		String database2 = "http://localhost:" + currentPortNumber + "/undo";
		restTemplate.delete(database2, Void.class);
		restTemplate.delete(database2, Void.class);
	}

	public void deleteUndoItem(String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo";
		restTemplate.delete(database2, Void.class);
	}

	public void deleteUndoItembyId(String currentPortNumber, long id) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo/" + id;
		restTemplate.delete(database2, Void.class);
	}

	public ResponseEntity<EmbeddedFile> renameFile(String currentPortNumber, Long id, String oldName) {
		String url = "http://localhost:"+currentPortNumber+"/files/" + id + "/rename";
		HttpEntity<String> request = new HttpEntity<>(oldName);
		return restTemplate.exchange(url, HttpMethod.PUT, request, EmbeddedFile.class);
	}

	public void deleteUndoAll(String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo/all";
		restTemplate.delete(database2, Void.class);
	}

	public void updateUndoItem(UndoItem undoAction, String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo";
		restTemplate.postForObject(database2, undoAction, Void.class);

	}

	public void updateNoteInCollection(String currentPortNumber, Long id, Note newNote) {
		String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + id + "/notes/" + newNote.getId();
		restTemplate.postForObject(dataBase, newNote, Void.class);
	}

	public void undoUpdate(String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo/update";
		restTemplate.delete(database2, Void.class);
	}

	public void undoMore(UndoItem undoMore, String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo";
		restTemplate.delete(database2, Void.class);
		restTemplate.postForObject(database2, undoMore, Void.class);
	}

	public Collection getNoteFromColelction(String currentPortNumber, String id) {
		String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + id;
		return restTemplate.getForObject(dataBase, Collection.class);
	}

	public void updateUndoItem2(UndoItem undoAction, String currentPortNumber) {
		String database2 = "http://localhost:"+currentPortNumber+"/undo";
		restTemplate.postForEntity(database2, undoAction, Void.class);
	}

	public ResponseEntity<EmbeddedFile> getResponse(String currentPortNumber, long id, MultiValueMap<String, Object> body, HttpHeaders headers) {
		String url = "http://localhost:"+currentPortNumber+"/files/" + id;
		HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
		return restTemplate.exchange(url, HttpMethod.POST,
				requestEntity, EmbeddedFile.class);
	}

	public void postUndoItem(UndoItem undoAction, String currentPortNumber) {
		String dataBase = "http://localhost:"+currentPortNumber+"/undo";
		restTemplate.postForObject(dataBase, undoAction, Void.class);
	}

	public ResponseEntity<Void> getResponseDelete(String currentPortNumber, Long id) {
		String url = "http://localhost:"+currentPortNumber+"/files/" + id;
		return restTemplate.exchange(url, HttpMethod.DELETE, null, Void.class);

	}

	public ResponseEntity<EmbeddedFile> getResponsePut(HttpEntity<String> request, String currentPortNumber, Long id) {
		String url = "http://localhost:"+currentPortNumber+"/files/" + id + "/rename";
		return restTemplate.exchange(url, HttpMethod.PUT, request, EmbeddedFile.class);
	}

	public void postCollections(String currentPortNumber, Collection selectedCollection) {
		String database = "http://localhost:" + currentPortNumber+"/collections";
		restTemplate.postForObject(database, selectedCollection, Void.class);
	}

	public void postCollectionsEntity(HttpEntity<Collection> requestEntity, String currentPortNumber) {
		// try posting to check for errors
		String dataBase = "http://localhost:"+currentPortNumber+"/collections";
		restTemplate.postForObject(dataBase,requestEntity, Void.class);
	}

	public void deleteCollection(String currentPortNumber, Long id) {
		String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + id;
		restTemplate.delete(dataBase);
	}

}