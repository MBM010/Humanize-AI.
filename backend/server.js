import express from 'express';
const app = express();
app.use(express.json({ limit: '64kb' }));
app.get('/health', (_req, res) => res.json({ ok: true }));
app.post('/api/humanize', async (req, res) => {
  const { text, style } = req.body ?? {};
  if (typeof text !== 'string' || !text.trim()) return res.status(400).json({ error: 'Text is required.' });
  if (text.length > 20000) return res.status(413).json({ error: 'Text too long.' });
  const key = process.env.AI_PROVIDER_API_KEY;
  const endpoint = process.env.AI_PROVIDER_URL;
  const model = process.env.AI_MODEL;
  if (!key || !endpoint || !model) return res.status(503).json({ error: 'AI provider is not configured.' });
  const prompt = 'Rewrite in a ' + String(style || 'Natural & Conversational') + ' style. Preserve meaning and facts. Return only the revised text.\n\n' + text;
  try {
    const upstream = await fetch(endpoint, { method: 'POST', headers: { 'Content-Type': 'application/json', Authorization: 'Bearer ' + key }, body: JSON.stringify({ model, messages: [{ role: 'user', content: prompt }] }) });
    if (!upstream.ok) return res.status(502).json({ error: 'AI provider request failed.' });
    const data = await upstream.json();
    const result = data.choices?.[0]?.message?.content;
    if (typeof result !== 'string' || !result.trim()) return res.status(502).json({ error: 'No rewritten text returned.' });
    return res.json({ result });
  } catch { return res.status(502).json({ error: 'Unable to contact AI provider.' }); }
});
app.listen(Number(process.env.PORT || 8080));