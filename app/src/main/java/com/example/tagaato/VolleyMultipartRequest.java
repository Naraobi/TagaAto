package com.example.tagaato;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Map;

public abstract class VolleyMultipartRequest extends Request<NetworkResponse> {

    private final Response.Listener<NetworkResponse> mListener;
    private final Response.ErrorListener mErrorListener;

    private static final String LINE_FEED = "\r\n";
    private final String boundary = "VolleyMultipartBoundary";

    public VolleyMultipartRequest(int method, String url,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        this.mListener = listener;
        this.mErrorListener = errorListener;
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }

    @Override
    public void deliverError(com.android.volley.VolleyError error) {
        mErrorListener.onErrorResponse(error);
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + boundary;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        try {
            // Add form parameters
            Map<String, String> params = getParams();
            if (params != null && params.size() > 0) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    bos.write(("--" + boundary + LINE_FEED).getBytes("UTF-8"));
                    bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"" + LINE_FEED).getBytes("UTF-8"));
                    bos.write(("Content-Type: text/plain; charset=UTF-8" + LINE_FEED).getBytes("UTF-8"));
                    bos.write(LINE_FEED.getBytes("UTF-8"));
                    bos.write(entry.getValue().getBytes("UTF-8"));
                    bos.write(LINE_FEED.getBytes("UTF-8"));
                }
            }

            // Add file data
            Map<String, DataPart> byteData = getByteData();
            if (byteData != null && byteData.size() > 0) {
                for (Map.Entry<String, DataPart> entry : byteData.entrySet()) {
                    DataPart dataFile = entry.getValue();
                    bos.write(("--" + boundary + LINE_FEED).getBytes("UTF-8"));
                    bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\"" + dataFile.getFileName() + "\"" + LINE_FEED).getBytes("UTF-8"));
                    bos.write(("Content-Type: " + dataFile.getType() + LINE_FEED).getBytes("UTF-8"));
                    bos.write(LINE_FEED.getBytes("UTF-8"));
                    bos.write(dataFile.getContent());
                    bos.write(LINE_FEED.getBytes("UTF-8"));
                }
            }

            bos.write(("--" + boundary + "--" + LINE_FEED).getBytes("UTF-8"));

        } catch (IOException e) {
            e.printStackTrace();
        }

        return bos.toByteArray();
    }

    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {
        return super.getHeaders();
    }

    protected abstract Map<String, DataPart> getByteData() throws AuthFailureError;

    @Override
    protected abstract Map<String, String> getParams() throws AuthFailureError;

    public static class DataPart {
        private final String fileName;
        private final byte[] content;
        private final String type;

        public DataPart(String name, byte[] data, String type) {
            fileName = name;
            content = data;
            this.type = type;
        }

        public String getFileName() {
            return fileName;
        }

        public byte[] getContent() {
            return content;
        }

        public String getType() {
            return type;
        }
    }
}
