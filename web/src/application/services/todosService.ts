import type { ITodoRepository } from '../../application/repositories/ITodoRepository';
import { ApiError } from './apiError';
import { reportError } from './errorReporter';
import type { Todo, CreateTodoInput, UpdateTodoInput } from '../../domain/types/todo';

export const TodosService = ({ todosApi }: { todosApi: ITodoRepository }) => ({
  async getAll(): Promise<Todo[]> {
    try {
      return await todosApi.getAll();
    } catch (err) {
      reportError(err, { op: 'todosService.getAll' });
      throw new ApiError('할일 목록을 불러오는 중 오류가 발생했습니다.', { cause: err });
    }
  },

  async getById(id: string): Promise<Todo | null> {
    try {
      return await todosApi.getById(id);
    } catch (err) {
      reportError(err, { op: 'todosService.getById', id });
      throw new ApiError('할일을 불러오는 중 오류가 발생했습니다.', { cause: err });
    }
  },

  async create(input: CreateTodoInput): Promise<Todo> {
    try {
      return await todosApi.create(input);
    } catch (err) {
      reportError(err, { op: 'todosService.create' });
      throw new ApiError('할일 생성 중 오류가 발생했습니다.', { cause: err });
    }
  },

  async update(id: string, input: UpdateTodoInput): Promise<Todo | null> {
    try {
      return await todosApi.update(id, input);
    } catch (err) {
      reportError(err, { op: 'todosService.update', id });
      throw new ApiError('할일 수정 중 오류가 발생했습니다.', { cause: err });
    }
  },

  async delete(id: string): Promise<boolean> {
    try {
      return await todosApi.delete(id);
    } catch (err) {
      reportError(err, { op: 'todosService.delete', id });
      throw new ApiError('할일 삭제 중 오류가 발생했습니다.', { cause: err });
    }
  },

  async toggle(id: string): Promise<Todo | null> {
    try {
      return await todosApi.toggle(id);
    } catch (err) {
      reportError(err, { op: 'todosService.toggle', id });
      throw new ApiError('할일 상태 변경 중 오류가 발생했습니다.', { cause: err });
    }
  },
});
