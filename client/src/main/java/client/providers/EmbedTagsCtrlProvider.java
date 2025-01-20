package client.providers;

import client.EmbedTagsCtrl;
import client.Interfaces.IVariables;
import client.NoteCollectionCtrl;
import client.NoteService;
import client.Variables;
import com.google.inject.Inject;
import com.google.inject.Provider;

public class EmbedTagsCtrlProvider implements Provider<EmbedTagsCtrl> {
    @Inject
    private IVariables var;
    @Inject
    private NoteService noteService;


    @Override
    public EmbedTagsCtrl get() {
        return new EmbedTagsCtrl(var, noteService);
    }
}
