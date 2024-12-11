package server.api;

import commons.Note;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import server.service.NoteSrv;

import java.util.List;

public class NoteCtrl {
    private final NoteSrv noteService;

    public NoteCtrl(NoteSrv noteService) {
        this.noteService = noteService;
    }

    @RequestMapping(value = "/filter", method = RequestMethod.GET)
    public ResponseEntity<List<Note>> getNotesByTags(@RequestParam List<String> tags) {
        return new ResponseEntity<>(noteService.findNotesByTags(tags), HttpStatus.OK);
    }
}
