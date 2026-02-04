import { defineStore } from "pinia";

export const useStore = defineStore("main", {
  //   state: () => ({}),
  getters: {
    server: () => {
      return "http://localhost:8080";
    },
  },
});
