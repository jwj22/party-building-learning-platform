import request from './axios';

export function getBankList(params) {
  return request.get('/api/bank/list', { params });
}

export function createBank(data) {
  return request.post('/api/bank/create', data, {
    headers: { 'Content-Type': 'application/json' }
  });
}

export function updateBank(data) {
  return request.put('/api/bank/update', data, {
    headers: { 'Content-Type': 'application/json' }
  });
}

export function deleteBank(bankId) {
  return request.delete(`/api/bank/delete/${bankId}`, {
    headers: { 'Content-Type': 'application/json' }
  });
}

export function getQuestionList(bankId) {
  return request.get(`/api/question/list/${bankId}`);
}

export function addQuestion(data) {
  return request.post('/api/question/add', data, {
    headers: { 'Content-Type': 'application/json' }
  });
}

export function updateQuestion(data) {
  return request.put('/api/question/update', data, {
    headers: { 'Content-Type': 'application/json' }
  });
}

export function deleteQuestion(questionId) {
  return request.delete(`/api/question/delete/${questionId}`, {
    headers: { 'Content-Type': 'application/json' }
  });
}

export function getLearningStatistics(params) {
  return request.post('/api/admin/learningStatistics', params);
}

export function getStudentList(params) {
  return request.post('/api/admin/getUserList', params)
}