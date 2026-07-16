package lk.lifesystemsinc.agrospot.manager;

import lk.lifesystemsinc.agrospot.model.Buyer;

public class UserManager {

    /// this singleton pattern used to get the user date when login

    private static UserManager instance;
    private Buyer currentUser;

    private UserManager () {

        /// pirvate constructor

    }

    public static synchronized UserManager getInstance() {

        if (instance == null) {

            instance = new UserManager();

        }

        return instance;

    }

    public void setUser(Buyer buyer) {

        this.currentUser = buyer;

    }

    public Buyer getUser() {

        return currentUser;

    }

    public void clear() {

        currentUser = null;

    }

}
