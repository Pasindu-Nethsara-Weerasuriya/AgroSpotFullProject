package lk.lifesystemsinc.agrospotfarmer.manager;

import lk.lifesystemsinc.agrospotfarmer.model.Farmer;

public class UserManager {

    /// this singleton pattern used to get the user date when login

    private static UserManager instance;
    private Farmer currentUser;

    private UserManager() {

        /// pirvate constructor

    }

    public static synchronized UserManager getInstance() {

        if (instance == null) {

            instance = new UserManager();

        }

        return instance;

    }

    public static void setInstance(UserManager instance) {
        UserManager.instance = instance;
    }

    public Farmer getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(Farmer currentUser) {
        this.currentUser = currentUser;
    }

    public void clear() {

        currentUser = null;

    }

}
