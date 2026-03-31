import axios from "axios";
import { useStore } from "../store/store";
import type { Content } from "../types/FileTypes";
import { ref } from "vue";

export function useFileDownload(key: string, fileName: string) {
  const store = useStore();

  const server = store.server;
  const presignedURL = ref<string>();

  retrieveSignedURL(key, fileName);
  downloadFile(key, fileName);

  async function retrieveSignedURL(key: string, fileName: string) {
    const parameters = {
      fileName: fileName,
      key: key,
    };
    //Need to check against both courser and user content
    const response = await axios.get(server + "/retrieveUserFile", {
      params: parameters,
    });

    return response.data.presignedURL;
  }

  async function downloadFile(key: string, fileName: string) {
    try {
      presignedURL.value = await retrieveSignedURL(key, fileName);

      if (presignedURL.value == undefined) return;

      const response = await axios.get(presignedURL.value, {
        responseType: "blob",
      });

      const blob = new Blob([response.data], {
        type: "application/pdf",
      });

      const url = window.URL.createObjectURL(blob);

      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", fileName);
      document.body.appendChild(link);
      link.click();

      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (e) {
      console.log("Download failed", e);
    }
  }

  return {};
}
