package client.providers;

import client.Interfaces.IVariables;
import client.MiscCtrl;
import com.google.inject.Inject;
import com.google.inject.Provider;

public class MiscCtrlProvider implements Provider<MiscCtrl>{

    @Inject
    private IVariables variables;

    @Override
    public MiscCtrl get() {
        return new MiscCtrl(variables);
    }
}
