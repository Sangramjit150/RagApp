import { createAsyncThunk } from "@reduxjs/toolkit";
import api, { errorPayload } from "../api";

export const fetchDocuments = createAsyncThunk(
  "document/fetchDocuments",
  async ({ workspaceId, page = 0, q, status, sourceType }, { signal, rejectWithValue }) => {
    try {
      const { data } = await api.get(`/api/document/getList/${workspaceId}`, {
        signal,
        params: { page, size: 20, sort: "createdAt,desc", ...(q ? { q } : {}), ...(status ? { status } : {}), ...(sourceType ? { sourceType } : {}) },
      });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const fetchAttachedDocuments = createAsyncThunk(
  "document/fetchAttachedDocuments",
  async (chatId, { signal, rejectWithValue }) => {
    try {
      const { data } = await api.get(`/api/chat/attach/${chatId}`, { signal });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const uploadDocument = createAsyncThunk(
  "document/uploadDocument",
  async ({ workspaceId, file, displayName }, { signal, rejectWithValue }) => {
    try {
      const form = new FormData();
      form.append("file", file);
      if (displayName?.trim()) form.append("displayName", displayName.trim());
      const { data } = await api.post(
        `/api/document/upload/${workspaceId}`,
        form,
        { signal, timeout: 120000 },
      );
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const attachDocuments = createAsyncThunk(
  "document/attachDocuments",
  async ({ chatId, documentIds }, { signal, rejectWithValue }) => {
    try {
      await api.post(`/chats/${chatId}/documents`, { documentIds }, { signal });
      const { data } = await api.get(`/api/chat/getAttachedList/${chatId}`, { signal });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const detachDocument = createAsyncThunk(
  "document/detachDocument",
  async ({ chatId, documentId }, { signal, rejectWithValue }) => {
    try {
      await api.delete(`/chats/${chatId}/documents/${documentId}`, { signal });
      const { data } = await api.get(`/api/chat/getAttachedList/${chatId}`, { signal });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const retryDocument = createAsyncThunk(
  "document/retryDocument",
  async ({ documentId }, { signal, rejectWithValue }) => {
    try {
      const { data } = await api.post(`/api/document/retry/${documentId}`, null, {
        signal,
      });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const fetchDocument = createAsyncThunk(
  "document/fetchDocument",
  async (documentId, { signal, rejectWithValue }) => {
    try {
      const { data } = await api.get(`/api/document/getById/${documentId}`, { signal });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const fetchDocumentContent = createAsyncThunk(
  "document/fetchDocumentContent",
  async ({ documentId, offset = 0 }, { signal, rejectWithValue }) => {
    try {
      const { data } = await api.get(`/api/document/getContent/${documentId}/content`, {
        signal,
        params: { offset, limit: 8000 },
      });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const fetchDocumentDownload = createAsyncThunk(
  "document/fetchDocumentDownload",
  async (documentId, { signal, rejectWithValue }) => {
    try {
      const { data } = await api.get(`/api/document/download/${documentId}`, {
        signal,
      });
      return data.data;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);

export const deleteDocument = createAsyncThunk(
  "document/deleteDocument",
  async (documentId, { signal, rejectWithValue }) => {
    try {
      await api.delete(`/api/document/delete/${documentId}`, { signal });
      return documentId;
    } catch (error) {
      return rejectWithValue(errorPayload(error));
    }
  },
);
