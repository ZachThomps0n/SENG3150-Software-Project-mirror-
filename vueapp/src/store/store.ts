import axios from "axios";
import { defineStore } from "pinia";
import type { DashConfig, User } from "../types/General.types";
import type { Content } from "../types/FileTypes";

export const useStore = defineStore("main", {
  state: () => ({
    dashConfig: {
      courseList: [],
    } as DashConfig,
    server: "http://localhost:8080/api",
    login: false,
    userID: -1, //If -1 then invalid user ID
    files: [] as Content[],
    userToken: localStorage.getItem("token") || "",
  }),
  getters: {
    filesByCourse: (state) => {
      return state.files.reduce(
        (groups, file) => {
          const id = file.course.course_id || -1;
          if (!groups[id]) groups[id] = [];

          groups[id].push(file);

          return groups;
        },
        {} as Record<number, Content[]>,
      );
    },
    allFiles: (state) => {
      return state.files;
    },
    userId: (state) => {
      return state.userID;
    },
    getServer: (state) => {
      return state.server;
    },
  },
  actions: {
    reloadFromLocalStorage() {
      const token = localStorage.getItem("token");
      const raw_user = localStorage.getItem("studybuddy_user");

      if (token && !this.isTokenExpired(token) && raw_user) {
        const user = JSON.parse(raw_user);
        this.userToken = token;
        this.userID = user.userId;
      } else {
        this.logout();
      }
    },
    //Pull actual user ID once user it logged in.
    // Call function once loging action done.
    async fetchDashConfig() {
      try {
        if (this.userID == -1) return;
        const requestParameters = {
          userId: this.userID, //To be upadted when user is logged in
        };

        const response = await axios.get(`${this.server}/dashconfig`, {
          params: requestParameters,
        });

        this.dashConfig = response.data;
      } catch (error) {
        console.error("Failed to load dash config");
      }
    },
    async fetchUserFiles() {
      try {
        if (this.userId == -1) return [];

        const requestData = {
          id: this.userId, //To be upadted when user is logged in
        };

        const response = await axios.get(`${this.server}/allUserFiles`, {
          params: requestData,
        });

        this.files = response.data.usersContent;
      } catch (e) {
        console.log(e);
      }
    },
    isTokenExpired(token: string | undefined) {
      try {
        if (!token) return true;
        const base64Url = token.split(".")[1];
        if (!base64Url) return true;
        const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");
        const payload = JSON.parse(window.atob(base64));
        const expiry = payload.exp * 1000;
        return Date.now() >= expiry;
      } catch (e) {
        return true;
      }
    },
    setUserId(id: number) {
      this.userID = id;
    },
    setUserToken(token: string) {
      this.userToken = token;
    },
    logout() {
      this.userID = -1;
      this.userToken = "";
      localStorage.removeItem("token");
      localStorage.removeItem("studybuddy_user");
    },
  },
});
